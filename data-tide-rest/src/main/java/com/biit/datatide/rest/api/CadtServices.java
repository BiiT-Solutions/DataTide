package com.biit.datatide.rest.api;

import com.biit.datatide.core.cadt.StatusReport;
import com.biit.datatide.core.controllers.CadtController;
import com.biit.datatide.logger.DataTideLogger;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cadt")
public class CadtServices {

    private final CadtController cadtController;

    public CadtServices(CadtController cadtController) {
        this.cadtController = cadtController;
    }


    @Operation(summary = "Generates a number of cadt forms and send them to kafka.", security = @SecurityRequirement(name = "bearerAuth"))
    @PreAuthorize("hasAnyAuthority(@securityService.adminPrivilege)")
    @PutMapping(value = "/generate/{number}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void createCadtForms(@Parameter(description = "Number of CADT forms to be generated.")
                                @PathVariable("number") int number,
                                Authentication authentication, HttpServletResponse response) {
        DataTideLogger.info(this.getClass(), "Requesting '{}' random data.", number);
        cadtController.sendFormsEvents(number, authentication.getName());
    }

    @Operation(summary = "Returns the status of the latest process.", security = @SecurityRequirement(name = "bearerAuth"))
    @PreAuthorize("hasAnyAuthority(@securityService.adminPrivilege)")
    @GetMapping(value = "/status", produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public StatusReport getStatus(Authentication authentication, HttpServletResponse response) {
        return cadtController.getStatusReport();
    }


    @Operation(summary = "Stops the latest process.", security = @SecurityRequirement(name = "bearerAuth"))
    @PreAuthorize("hasAnyAuthority(@securityService.adminPrivilege)")
    @GetMapping(value = "/stop")
    @ResponseStatus(HttpStatus.OK)
    public void stopProcess(Authentication authentication, HttpServletResponse response) {
        DataTideLogger.warning(this.getClass(), "User '{}' is stopping the process.", authentication.getName());
        cadtController.stopThread();
    }
}
