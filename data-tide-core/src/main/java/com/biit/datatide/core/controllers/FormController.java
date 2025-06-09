package com.biit.datatide.core.controllers;

import com.biit.datatide.core.cadt.Status;
import com.biit.datatide.core.cadt.StatusReport;
import com.biit.datatide.core.kafka.FormEventSender;
import com.biit.datatide.core.models.FormGenerator;
import com.biit.datatide.core.providers.NameProvider;
import com.biit.datatide.logger.DataTideLogger;
import com.biit.form.result.FormResult;
import com.biit.server.exceptions.InvalidRequestException;
import com.biit.server.security.CreateUserRequest;
import com.biit.server.security.IAuthenticatedUser;
import com.biit.usermanager.client.exceptions.ElementNotFoundException;
import com.biit.usermanager.client.providers.TeamManagerClient;
import com.biit.usermanager.client.providers.UserManagerClient;
import com.biit.usermanager.dto.TeamDTO;
import com.biit.utils.string.RandomPasswordGenerator;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public abstract class FormController {


    private static final int PASSWORD_LENGTH = 10;

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserManagerClient userManagerClient;

    private final TeamManagerClient teamManagerClient;

    private final FormEventSender formEventSender;

    private final NameProvider nameProvider;

    private static final AtomicBoolean RUNNING = new AtomicBoolean(false);

    private StatusReport statusReport;

    protected FormController(UserManagerClient userManagerClient, TeamManagerClient teamManagerClient, FormEventSender formEventSender,
                             NameProvider nameProvider) {
        this.userManagerClient = userManagerClient;
        this.teamManagerClient = teamManagerClient;
        this.formEventSender = formEventSender;
        this.nameProvider = nameProvider;
    }

    public List<FormResult> generateForms(int number, String createdBy) {
        final List<FormResult> forms = new ArrayList<>();
        for (int i = 0; i < number; i++) {
            //Create User.
            final IAuthenticatedUser user = createUser(createdBy, null, null);

            if (user == null) {
                DataTideLogger.warning(this.getClass(), "User creation failed.");
                continue;
            }

            //Create Form
            forms.add(generateForm(user));

            try {
                TimeUnit.SECONDS.sleep(getWaitUntilNextForm());
            } catch (InterruptedException e) {
                try {
                    DataTideLogger.errorMessage(this.getClass(), e);
                    Thread.currentThread().interrupt();
                } finally {
                    Thread.currentThread().interrupt();
                }
            }
        }
        return forms;
    }

    public abstract FormGenerator getGenerator();

    public FormResult generateForm(IAuthenticatedUser submitter) {
        final FormGenerator formGenerator = getGenerator();
        formGenerator.generateForm(LocalDateTime.now());
        final FormResult formResult = formGenerator.getForm();
        formResult.setSubmittedBy(submitter.getUsername());
        return formResult;
    }

    public abstract long getWaitUntilNextForm();

    public void sendFormsEvents(int number, String organization, String team, boolean reuseUsers, int reuseUsersFrom, String createdBy) {
        if (!RUNNING.get()) {
            statusReport = new StatusReport();
            statusReport.setTotal(number);
            statusReport.setStartedBy(createdBy);

            final long totalUsers;
            if (reuseUsers) {
                totalUsers = countUsers(organization, team);
            } else {
                totalUsers = 0L;
            }

            new Thread(() -> {
                RUNNING.set(true);
                statusReport.setStatus(Status.RUNNING);
                DataTideLogger.info(this.getClass(), "Creating '{}' events by '{}'.", number, createdBy);
                for (int i = 0; i < number && RUNNING.get(); i++) {
                    DataTideLogger.info(this.getClass(), "Creating data '{}' of '{}'.", i + 1, number);
                    statusReport.setCurrentIteration(i + 1);
                    final IAuthenticatedUser user;

                    if (reuseUsers && i < totalUsers) {
                        //Get existing User.
                        user = getUser(organization, team, reuseUsersFrom + i);
                    } else {
                        //Create User.
                        user = createUser(createdBy, organization, team);
                    }

                    if (user == null) {
                        DataTideLogger.warning(this.getClass(), "User creation failed.");
                        statusReport.increaseFailures();
                        continue;
                    }

                    //Create Form
                    final FormResult formResult = generateForm(user);

                    //Send form
                    formEventSender.sendFormResultEvents(formResult, formResult.getSubmittedBy(), null, null);

                    DataTideLogger.debug(this.getClass(), "Form '{}' from '{}' has been sent.", formResult.getLabel(), user.getUsername());
                    statusReport.increaseSuccess();

                    try {
                        DataTideLogger.debug(this.getClass(), "Waiting '{}' seconds....", getWaitUntilNextForm());
                        TimeUnit.SECONDS.sleep(getWaitUntilNextForm());
                    } catch (InterruptedException e) {
                        try {
                            DataTideLogger.errorMessage(this.getClass(), e);
                            statusReport.increaseFailures();
                            RUNNING.set(false);
                            statusReport.setStatus(Status.FAILED);
                            //Delete user that cannot send the CADT.
                            userManagerClient.delete(user);
                        } finally {
                            Thread.currentThread().interrupt();
                        }
                    }
                }
                if (!RUNNING.get()) {
                    DataTideLogger.warning(this.getClass(), "Process stopped...");
                    DataTideLogger.info(this.getClass(), statusReport.toString());
                    statusReport.setStatus(Status.STOPPED);
                } else {
                    DataTideLogger.warning(this.getClass(), "Process finished!");
                    statusReport.setStatus(Status.FINISHED);
                    DataTideLogger.info(this.getClass(), statusReport.toString());
                }
                RUNNING.set(false);
            }).start();
        } else {
            DataTideLogger.info(this.getClass(), "Process already running. Stop it first!");
        }
    }

    private IAuthenticatedUser createUser(String createdBy, String organizationName, String teamName) {
        final String name = nameProvider.getName();
        final String lastname = nameProvider.getLastname();
        final String username = nameProvider.getUsername(name, lastname);
        final String email = nameProvider.getEmail(name, lastname);
        if (userManagerClient.usernameExists(username)) {
            DataTideLogger.warning(this.getClass(), "User '{}' already exists!", username);
            return createUser(createdBy, organizationName, teamName);
        } else {
            try {
                final IAuthenticatedUser user = userManagerClient.create(new CreateUserRequest(username, email, name, lastname,
                        RandomPasswordGenerator.generateRandomPassword(PASSWORD_LENGTH), null), createdBy);
                DataTideLogger.info(this.getClass(), "User '{}' has been created!", user);
                if (user == null || user.getUsername() == null) {
                    throw new InvalidRequestException(this.getClass(), "User generation failed!");
                }
                String desiredTeamName = teamName;
                if (organizationName != null) {
                    if (desiredTeamName == null) {
                        //Assign random team
                        final List<TeamDTO> teams = new ArrayList<>(teamManagerClient.findByOrganization(organizationName));
                        if (!teams.isEmpty()) {
                            desiredTeamName = teams.get(RANDOM.nextInt(teams.size())).getName();
                        }
                    }
                    if (desiredTeamName != null) {
                        teamManagerClient.assign(desiredTeamName, organizationName, user.getUsername());
                        DataTideLogger.info(this.getClass(), "User '{}' has been assigned to team '{}' from organization '{}'!",
                                user.getUsername(), desiredTeamName, organizationName);
                    } else {
                        DataTideLogger.warning(this.getClass(), "User '{}' cannot be assigned to a tem from organization '{}'!",
                                user.getUsername(), organizationName);
                    }
                }
                return user;
            } catch (ElementNotFoundException e) {
                DataTideLogger.errorMessage(this.getClass(), e);
                throw e;
            } catch (Exception ex) {
                try {
                    TimeUnit.SECONDS.sleep(getWaitUntilNextForm());
                    return createUser(createdBy, organizationName, teamName);
                } catch (InterruptedException e) {
                    try {
                        DataTideLogger.errorMessage(this.getClass(), e);
                        return null;
                    } finally {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        }
    }


    private IAuthenticatedUser getUser(String organizationName, String teamName, int index) {
        final Collection<IAuthenticatedUser> users;
        if (organizationName == null) {
            users = userManagerClient.findAll(index, 1);
        } else if (teamName == null) {
            users = userManagerClient.findByOrganization(organizationName, index, 1);
        } else {
            users = userManagerClient.findByTeam(organizationName, teamName, index, 1);
        }
        if (users.isEmpty()) {
            return null;
        }
        return users.iterator().next();
    }

    private long countUsers(String organizationName, String teamName) {
        if (organizationName == null) {
            return userManagerClient.count();
        } else if (teamName == null) {
            return userManagerClient.countByOrganization(organizationName);
        } else {
            return userManagerClient.countByTeam(organizationName, teamName);
        }
    }


    public StatusReport getStatusReport() {
        return statusReport;
    }


    public void stopThread() {
        RUNNING.set(false);
    }
}
