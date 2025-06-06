package com.biit.datatide.core.controllers;

import com.biit.datatide.core.cadt.CadtGenerator;
import com.biit.datatide.core.kafka.FormEventSender;
import com.biit.datatide.core.models.FormGenerator;
import com.biit.datatide.core.providers.NameProvider;
import com.biit.form.result.FormResult;
import com.biit.server.security.IAuthenticatedUser;
import com.biit.usermanager.client.providers.TeamManagerClient;
import com.biit.usermanager.client.providers.UserManagerClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;

@Controller
public class CadtController extends FormController {

    @Value("${cadt.waiting.time:40}")
    private long waitUntilNextForm;

    public CadtController(UserManagerClient userManagerClient, TeamManagerClient teamManagerClient,
                          FormEventSender formEventSender, NameProvider nameProvider) {
        super(userManagerClient, teamManagerClient, formEventSender, nameProvider);
    }


    @Override
    public FormResult generateForm(IAuthenticatedUser submitter) {
        final CadtGenerator cadtGenerator = new CadtGenerator();
        cadtGenerator.generateForm(LocalDateTime.now());
        final FormResult formResult = cadtGenerator.getForm();
        formResult.setSubmittedBy(submitter.getUsername());
        return formResult;
    }

    public FormGenerator getGenerator() {
        return new CadtGenerator();
    }

    @Override
    public long getWaitUntilNextForm() {
        return waitUntilNextForm;
    }
}
