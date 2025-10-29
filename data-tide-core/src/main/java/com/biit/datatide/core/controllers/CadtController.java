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
