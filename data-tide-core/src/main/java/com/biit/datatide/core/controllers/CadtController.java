package com.biit.datatide.core.controllers;

import com.biit.datatide.core.cadt.CadtGenerator;
import com.biit.datatide.core.cadt.Status;
import com.biit.datatide.core.cadt.StatusReport;
import com.biit.datatide.core.kafka.FormEventSender;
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
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

@Controller
public class CadtController {

    private static final int PASSWORD_LENGTH = 10;

    private static final SecureRandom RANDOM = new SecureRandom();

    private final FormEventSender formEventSender;

    private final UserManagerClient userManagerClient;

    private final TeamManagerClient teamManagerClient;

    private final NameProvider nameProvider;

    private StatusReport statusReport;

    private final AtomicBoolean running = new AtomicBoolean(false);

    @Value("${cadt.waiting.time:40}")
    private long waitUntilNextForm;

    public CadtController(FormEventSender formEventSender, UserManagerClient userManagerClient, TeamManagerClient teamManagerClient,
                          NameProvider nameProvider) {
        this.formEventSender = formEventSender;
        this.userManagerClient = userManagerClient;
        this.teamManagerClient = teamManagerClient;
        this.nameProvider = nameProvider;
    }


    public void sendFormsEvents(int number, String organization, String team, String createdBy) {
        if (!running.get()) {
            statusReport = new StatusReport();
            statusReport.setTotal(number);
            statusReport.setStartedBy(createdBy);

            new Thread(() -> {
                running.set(true);
                statusReport.setStatus(Status.RUNNING);
                DataTideLogger.info(this.getClass(), "Creating '{}' events by '{}'.", number, createdBy);
                for (int i = 0; i < number && running.get(); i++) {
                    DataTideLogger.info(this.getClass(), "Creating data '{}' of '{}'.", i + 1, number);
                    statusReport.setCurrentIteration(i + 1);
                    //Create User.
                    final IAuthenticatedUser user = createUser(createdBy, organization, team);

                    if (user == null) {
                        DataTideLogger.warning(this.getClass(), "User creation failed.");
                        statusReport.increaseFailures();
                        continue;
                    }

                    //Create Form
                    final FormResult formResult = generateForm(user);

                    //Send form
                    formEventSender.sendFormResultEvents(formResult, formResult.getSubmittedBy(), null, null);

                    DataTideLogger.debug(this.getClass(), "CADT form from '{}' has been sent.", user.getUsername());
                    statusReport.increaseSuccess();

                    try {
                        DataTideLogger.debug(this.getClass(), "Waiting '{}' seconds....", waitUntilNextForm);
                        TimeUnit.SECONDS.sleep(waitUntilNextForm);
                    } catch (InterruptedException e) {
                        try {
                            DataTideLogger.errorMessage(this.getClass(), e);
                            statusReport.increaseFailures();
                            running.set(false);
                            statusReport.setStatus(Status.FAILED);
                            //Delete user that cannot send the CADT.
                            userManagerClient.delete(user);
                        } finally {
                            Thread.currentThread().interrupt();
                        }
                    }
                }
                if (!running.get()) {
                    DataTideLogger.warning(this.getClass(), "Process stopped...");
                    DataTideLogger.info(this.getClass(), statusReport.toString());
                    statusReport.setStatus(Status.STOPPED);
                } else {
                    statusReport.setStatus(Status.FINISHED);
                }
                running.set(false);
            }).start();
        } else {
            DataTideLogger.info(this.getClass(), "Process already running. Stop it first!");
        }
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
                TimeUnit.SECONDS.sleep(waitUntilNextForm);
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
                    TimeUnit.SECONDS.sleep(waitUntilNextForm);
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


    public FormResult generateForm(IAuthenticatedUser submitter) {
        final CadtGenerator cadtGenerator = new CadtGenerator();
        cadtGenerator.generateForm(LocalDateTime.now());
        final FormResult formResult = cadtGenerator.getForm();
        formResult.setSubmittedBy(submitter.getUsername());
        return formResult;
    }


    public StatusReport getStatusReport() {
        return statusReport;
    }


    public void stopThread() {
        running.set(false);
    }
}
