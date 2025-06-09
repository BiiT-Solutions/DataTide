package com.biit.datatide.core.controllers;

import com.biit.datatide.core.kafka.FormEventSender;
import com.biit.datatide.core.models.FormGenerator;
import com.biit.datatide.core.nca.NcaGenerator;
import com.biit.datatide.core.providers.NameProvider;
import com.biit.usermanager.client.providers.TeamManagerClient;
import com.biit.usermanager.client.providers.UserManagerClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;

@Controller
public class NcaController extends FormController {


    @Value("${nca.waiting.time:10}")
    private long waitUntilNextForm;

    public NcaController(UserManagerClient userManagerClient, TeamManagerClient teamManagerClient,
                         FormEventSender formEventSender, NameProvider nameProvider) {
        super(userManagerClient, teamManagerClient, formEventSender, nameProvider);
    }

    @Override
    public FormGenerator getGenerator() {
        return new NcaGenerator();
    }


    @Override
    public long getWaitUntilNextForm() {
        return waitUntilNextForm;
    }
}
