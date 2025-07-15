package com.biit.datatide.core.controllers;

import com.biit.datatide.core.cadt.CadtGenerator;
import com.biit.datatide.core.kafka.FormEventSender;
import com.biit.datatide.core.providers.NameProvider;
import com.biit.form.result.FormResult;
import com.biit.server.security.model.IAuthenticatedUser;
import com.biit.usermanager.client.providers.TeamManagerClient;
import com.biit.usermanager.client.providers.UserManagerClient;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;

@Controller
public class CadtController extends FormController {

    private final CadtGenerator cadtGenerator;

    public CadtController(UserManagerClient userManagerClient, TeamManagerClient teamManagerClient,
                          FormEventSender formEventSender, NameProvider nameProvider, CadtGenerator cadtGenerator) {
        super(userManagerClient, teamManagerClient, formEventSender, nameProvider, cadtGenerator);
        this.cadtGenerator = cadtGenerator;
    }


    @Override
    public FormResult generateForm(String formLabel, int formVersion, Long organizationId, int probabilityBadAnswers, int probabilityGoodAnswers,
                                   int probabilityNormalAnswers, LocalDateTime creationTime, IAuthenticatedUser submitter) {
        final FormResult formResult = cadtGenerator.generateForm(LocalDateTime.now());
        if (submitter != null) {
            formResult.setSubmittedBy(submitter.getUsername());
        }
        return formResult;
    }
}
