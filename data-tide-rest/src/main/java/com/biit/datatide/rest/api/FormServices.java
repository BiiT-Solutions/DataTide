package com.biit.datatide.rest.api;

/*-
 * #%L
 * BiiT Data Tide Server (Rest)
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

import com.biit.datatide.core.cadt.StatusReport;
import com.biit.datatide.core.controllers.FormController;
import com.biit.datatide.logger.DataTideLogger;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/forms")
public class FormServices {

    private static final int DEFAULT_ANY_ANSWER_PROBABILITY = 100;

    @Value("${form.waiting.time:60}")
    private Long defaultFormWaitingTime;

    private final FormController formController;

    public FormServices(FormController formController) {
        this.formController = formController;
    }


    @Operation(summary = "Generates a number of cadt forms and send them to kafka. "
            + "If organization and team are set, random users will be assigned to an organization's team.",
            security = @SecurityRequirement(name = "bearerAuth"))
    @PreAuthorize("hasAnyAuthority(@securityService.adminPrivilege)")
    @PutMapping(value = "/generate/{number}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void createCadtForms(@Parameter(description = "Number of forms to be generated.")
                                @PathVariable("number") int number,
                                @Parameter(name = "formLabel", description = "Label of the form to create. Must exists on the resources or in Webforms")
                                @RequestParam(value = "formLabel") String formLabel,
                                @Parameter(name = "formVersion", description = "Version of the form to create. Must exists on the resources or in Webforms")
                                @RequestParam(value = "formVersion") int formVersion,
                                @Parameter(name = "organizationId",
                                        description = "Webforms' organization Id. Required only if the template is not on the resources folder and multiples "
                                                + "forms with the same name exists across multiples organizations.")
                                @RequestParam(value = "organizationId", required = false) Optional<Long> organizationId,
                                @Parameter(name = "probabilityFirstAnswers", description = "Probability that first answers have priority.")
                                @RequestParam(value = "probabilityFirstAnswers", required = false) Optional<Integer> probabilityFirstAnswers,
                                @Parameter(name = "probabilityLatestAnswers",
                                        description = "Probability that latest answers have priority on random selection.")
                                @RequestParam(value = "probabilityLatestAnswers", required = false) Optional<Integer> probabilityLatestAnswers,
                                @Parameter(name = "probabilityAnyAnswers", description = "Probability that any answers have priority on random selection.")
                                @RequestParam(value = "probabilityAnyAnswers", required = false) Optional<Integer> probabilityAnyAnswers,
                                @Parameter(name = "organization", description = "Users must pertain to this organization.")
                                @RequestParam(value = "organization", required = false) Optional<String> organization,
                                @Parameter(name = "team", description = "Users must pertain to this group.")
                                @RequestParam(value = "team", required = false) Optional<String> team,
                                @Parameter(name = "reuseUsers", description = "Do not create new users if possible.")
                                @RequestParam(value = "reuseUsers", required = false, defaultValue = "false") Optional<Boolean> reuseUsers,
                                @Parameter(name = "reuseUsersFrom", description = "Continue reusing users after this index.")
                                @RequestParam(value = "reuseUsersFrom", required = false) Optional<Integer> reuseUsersFrom,
                                @Parameter(name = "waitingTime",
                                        description = "Time sleep between form generations. Default value is set by 'form.waiting.time' property.")
                                @RequestParam(value = "waitingTime", required = false) Optional<Long> waitingTime,
                                Authentication authentication, HttpServletResponse response) {
        DataTideLogger.info(this.getClass(), "Requesting '{}' random data.", number);
        formController.sendFormsEvents(formLabel, formVersion, organizationId.orElse(null),
                probabilityFirstAnswers.orElse(0), probabilityLatestAnswers.orElse(0), probabilityAnyAnswers.orElse(DEFAULT_ANY_ANSWER_PROBABILITY),
                number, organization.orElse(null), team.orElse(null), reuseUsers.orElse(false),
                reuseUsersFrom.orElse(0), authentication.getName(), waitingTime.orElse(defaultFormWaitingTime));
    }


    @Operation(summary = "Returns the status of the latest process.", security = @SecurityRequirement(name = "bearerAuth"))
    @PreAuthorize("hasAnyAuthority(@securityService.adminPrivilege)")
    @GetMapping(value = "/status", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public StatusReport getStatus(Authentication authentication, HttpServletResponse response) {
        return formController.getStatusReport();
    }


    @Operation(summary = "Stops the latest process.", security = @SecurityRequirement(name = "bearerAuth"))
    @PreAuthorize("hasAnyAuthority(@securityService.adminPrivilege)")
    @GetMapping(value = "/stop")
    @ResponseStatus(HttpStatus.OK)
    public void stopProcess(Authentication authentication, HttpServletResponse response) {
        DataTideLogger.warning(this.getClass(), "User '{}' has stopped the process.", authentication.getName());
        formController.stopThread();
    }
}
