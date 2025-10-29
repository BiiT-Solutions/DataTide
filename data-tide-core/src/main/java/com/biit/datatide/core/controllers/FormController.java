package com.biit.datatide.core.controllers;

/*-
 * #%L
 * BiiT Data Tide Server (Core)
 * %%
 * Copyright (C) 2022 - 2025 BiiT Sourcing Solutions S.L.
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 * #L%
 */

import com.biit.datatide.core.cadt.Status;
import com.biit.datatide.core.cadt.StatusReport;
import com.biit.datatide.core.kafka.FormEventSender;
import com.biit.datatide.core.models.FormGenerator;
import com.biit.datatide.core.providers.NameProvider;
import com.biit.datatide.logger.DataTideLogger;
import com.biit.form.result.FormResult;
import com.biit.server.exceptions.InvalidRequestException;
import com.biit.server.security.CreateUserRequest;
import com.biit.server.security.model.IAuthenticatedUser;
import com.biit.usermanager.client.exceptions.ElementNotFoundException;
import com.biit.usermanager.client.providers.TeamManagerClient;
import com.biit.usermanager.client.providers.UserManagerClient;
import com.biit.usermanager.dto.TeamDTO;
import com.biit.usermanager.dto.UserDTO;
import com.biit.utils.string.RandomPasswordGenerator;
import org.springframework.stereotype.Controller;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

@Controller
public class FormController {


    private static final int PASSWORD_LENGTH = 10;
    private static final int DEFAULT_PROBABILITY = 100;

    private static final SecureRandom RANDOM = new SecureRandom();

    private final UserManagerClient userManagerClient;

    private final TeamManagerClient teamManagerClient;

    private final FormEventSender formEventSender;

    private final NameProvider nameProvider;

    private static final AtomicBoolean RUNNING = new AtomicBoolean(false);

    private StatusReport statusReport;

    private final FormGenerator formGenerator;

    protected FormController(UserManagerClient userManagerClient, TeamManagerClient teamManagerClient, FormEventSender formEventSender,
                             NameProvider nameProvider, FormGenerator formGenerator) {
        this.userManagerClient = userManagerClient;
        this.teamManagerClient = teamManagerClient;
        this.formEventSender = formEventSender;
        this.nameProvider = nameProvider;
        this.formGenerator = formGenerator;
    }

    protected FormResult generateForm(String formLabel, int formVersion, Long organizationId, int probabilityFirstAnswers, int probabilityLatestAnswers,
                                      int probabilityAnyAnswers, LocalDateTime creationTime, IAuthenticatedUser submitter) {
        final FormResult formResult = formGenerator.generateForm(
                formLabel, formVersion, organizationId,
                probabilityFirstAnswers, probabilityLatestAnswers, probabilityAnyAnswers,
                creationTime);
        if (submitter != null) {
            formResult.setSubmittedBy(submitter.getUsername());
        }
        return formResult;
    }


    public void sendFormsEvents(String formLabel, Integer formVersion, Long organizationId, Integer probabilityFirstAnswers, Integer probabilityLatestAnswers,
                                Integer probabilityAnyAnswers, Integer number, String organization, String team, boolean reuseUsers, int reuseUsersFrom,
                                String createdBy, long waitingTimeBetweenForms) {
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
                try {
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
                            user = createUser(createdBy, organization, team, waitingTimeBetweenForms);
                        }

                        if (user == null) {
                            DataTideLogger.warning(this.getClass(), "User creation failed.");
                            statusReport.increaseFailures();
                            continue;
                        }

                        //Create Form
                        final FormResult formResult = generateForm(formLabel, formVersion != null ? formVersion : 1, organizationId,
                                probabilityFirstAnswers != null ? probabilityFirstAnswers : DEFAULT_PROBABILITY,
                                probabilityLatestAnswers != null ? probabilityLatestAnswers : DEFAULT_PROBABILITY,
                                probabilityAnyAnswers != null ? probabilityAnyAnswers : DEFAULT_PROBABILITY,
                                LocalDateTime.now(), user);

                        //Send form
                        formEventSender.sendFormResultEvents(formResult, formResult.getSubmittedBy(), null, null);

                        DataTideLogger.debug(this.getClass(), "Form '{}' from '{}' has been sent.", formResult.getLabel(), user.getUsername());
                        statusReport.increaseSuccess();

                        try {
                            DataTideLogger.debug(this.getClass(), "Waiting '{}' seconds....", waitingTimeBetweenForms);
                            TimeUnit.SECONDS.sleep(waitingTimeBetweenForms);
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
                } catch (Exception e) {
                    //Something is wrong.
                    DataTideLogger.errorMessage(this.getClass(), e);
                    RUNNING.set(false);
                    Thread.currentThread().interrupt();
                }
            }).start();
        } else {
            DataTideLogger.info(this.getClass(), "Process already running. Stop it first!");
        }
    }


    private IAuthenticatedUser createUser(String createdBy, String organizationName, String teamName, long waitingTimeBetweenForms) {
        final String name = nameProvider.getName();
        final String lastname = nameProvider.getLastname();
        final String username = nameProvider.getUsername(name, lastname);
        final String email = nameProvider.getEmail(name, lastname);
        if (userManagerClient.usernameExists(username)) {
            DataTideLogger.warning(this.getClass(), "User '{}' already exists!", username);
            return createUser(createdBy, organizationName, teamName, waitingTimeBetweenForms);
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
                    TimeUnit.SECONDS.sleep(waitingTimeBetweenForms);
                    return createUser(createdBy, organizationName, teamName, waitingTimeBetweenForms);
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
        final Collection<UserDTO> users;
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
