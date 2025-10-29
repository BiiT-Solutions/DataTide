package com.biit.datatide.core.models;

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


import com.biit.datatide.core.providers.WebformToBaseForm;
import com.biit.datatide.core.providers.WebformsClient;
import com.biit.datatide.logger.DataTideLogger;
import com.biit.form.entity.BaseForm;
import com.biit.form.result.FormResult;
import com.biit.form.result.random.RandomFormGenerator;
import com.biit.form.result.random.RandomSelector;
import com.biit.persistence.entity.exceptions.FieldTooLongException;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.Scanner;
import java.util.stream.Collectors;

@Component
public class FormGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();

    //Higher value makes more possible to select extreme answers.
    private static final int RANDOM_ANSWERS_RATIO = 10;

    private final WebformsClient webformsClient;

    public FormGenerator(WebformsClient webformsClient) {
        super();
        this.webformsClient = webformsClient;
    }


    public FormResult generateForm(String formLabel, int formVersion, Long organizationId, int probabilityBadAnswers, int probabilityGoodAnswers,
                                   int probabilityNormalAnswers, LocalDateTime creationTime) {

        final FormResult form = initForm(formLabel, formVersion, creationTime);
        populateForm(form, formLabel, formVersion, organizationId, probabilityBadAnswers, probabilityGoodAnswers, probabilityNormalAnswers);
        return form;
    }


    private FormResult initForm(String formLabel, int formVersion, LocalDateTime creationTime) {
        final FormResult form = new FormResult();
        try {
            form.setUpdateTime();
            form.setLabel(formLabel);
            form.setVersion(formVersion);
            form.setCreationTime(Timestamp.valueOf(creationTime));
        } catch (FieldTooLongException e) {
            DataTideLogger.errorMessage(this.getClass(), e);
        }
        return form;
    }


    protected void populateForm(FormResult form, String formLabel, int formVersion, Long organizationId,
                                int probabilityBadAnswers, int probabilityGoodAnswers, int probabilityNormalAnswers) {
        try {
            final String template = getTemplate(formLabel, formVersion, organizationId);
            if (template == null) {
                DataTideLogger.severe(this.getClass(), "Cannot find NCA template.");
                return;
            }
            final BaseForm formTemplate = BaseForm.getFromJson(WebformToBaseForm.convert(template));

            final RandomSelector randomSelector;
            //Answer with higher indexes, have better values.
            final int value = RANDOM.nextInt(probabilityBadAnswers + probabilityGoodAnswers + probabilityNormalAnswers);
            if (value < probabilityBadAnswers) {
                randomSelector = RandomSelector.FIRST;
            } else if (value < probabilityGoodAnswers + probabilityBadAnswers) {
                randomSelector = RandomSelector.LATEST;
            } else {
                randomSelector = RandomSelector.NORMAL_DISTRIBUTION;
            }
            DataTideLogger.debug(this.getClass().getSimpleName(), "Random selector: " + randomSelector);
            final RandomFormGenerator randomFormGenerator = new RandomFormGenerator(formTemplate, randomSelector, RANDOM_ANSWERS_RATIO);
            randomFormGenerator.addChildren(form, formTemplate);
        } catch (Exception e) {
            DataTideLogger.errorMessage(this.getClass(), e);
        }
    }

    protected String getTemplate(String formLabel, int formVersion, Long organizationId) {
        String template = getResourcesTemplate(formLabel, formVersion);
        if (template == null) {
            template = getWebformsTemplate(formLabel, formVersion, organizationId);
        }
        return template;
    }


    private String getResourcesTemplate(String formLabel, int formVersion) {
        try (InputStream in = FormGenerator.class.getResourceAsStream("/forms/" + formLabel + "_v" + formVersion + ".json")) {
            if (in == null) {
                return null;
            }
            DataTideLogger.info(this.getClass(), "Loading resources from: /forms/" + formLabel + "_v" + formVersion + ".json");
            return new Scanner(in, StandardCharsets.UTF_8).useDelimiter("\n").tokens().collect(Collectors.joining(" "));
        } catch (Exception e) {
            DataTideLogger.severe(this.getClass(), e.getMessage());
        }
        return null;
    }

    private String getWebformsTemplate(String formLabel, int formVersion, Long organizationId) {
        return webformsClient.getFormData(new WebformsClient.FormRequest(formLabel, formVersion, organizationId));
    }


}
