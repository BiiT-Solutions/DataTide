package com.biit.datatide.core.cadt;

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


import com.biit.datatide.core.models.FormGenerator;
import com.biit.datatide.core.providers.WebformsClient;
import com.biit.datatide.logger.DataTideLogger;
import com.biit.form.result.CategoryResult;
import com.biit.form.result.FormResult;
import com.biit.form.result.QuestionWithValueResult;
import com.biit.form.result.RepeatableGroupResult;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class CadtGenerator extends FormGenerator {

    private static final String FORM_LABEL = "CADT";
    private static final Integer FORM_VERSION = 1;

    private static final String ARCHETYPES_CATEGORY_NAME = "archetype";
    private static final String ARCHETYPES_CATEGORY_LABEL = "Archetype cards";

    private static final String ARCHETYPES_GROUP1_NAME = "inspiration";
    private static final String ARCHETYPES_GROUP1_LABEL = "Group 1";

    private static final String ARCHETYPES_GROUP2_NAME = "structure";
    private static final String ARCHETYPES_GROUP2_LABEL = "Group 2";

    private static final String ARCHETYPES_GROUP1_QUESTION1_NAME = "nhm_card_choice1";
    private static final String ARCHETYPES_GROUP1_QUESTION1_LABEL = "Choose the card you like the most";

    private static final String ARCHETYPES_GROUP1_QUESTION2_NAME = "nhm_card_choice2";
    private static final String ARCHETYPES_GROUP1_QUESTION2_LABEL = "Choose the card you appeal the least";

    private static final String ARCHETYPES_GROUP1_QUESTION3_NAME = "nhm_card_choice3";
    private static final String ARCHETYPES_GROUP1_QUESTION3_LABEL = "Choose your second favourite card";

    private static final String ARCHETYPES_GROUP2_QUESTION1_NAME = "nhm_card_choice4";
    private static final String ARCHETYPES_GROUP2_QUESTION1_LABEL = "Choose the card you like the most";

    private static final String ARCHETYPES_GROUP2_QUESTION2_NAME = "nhm_card_choice5";
    private static final String ARCHETYPES_GROUP2_QUESTION2_LABEL = "Choose the card you appeal the least";

    private static final String ARCHETYPES_GROUP2_QUESTION3_NAME = "nhm_card_choice6";
    private static final String ARCHETYPES_GROUP2_QUESTION3_LABEL = "Choose your second favourite card";

    private static final String COMPETENCES_CATEGORY_NAME = "competency";
    private static final String COMPETENCES_CATEGORY_LABEL = "Competency cards";

    private static final String COMPETENCES_QUESTION_NAME = "competency_choice";
    private static final String COMPETENCES_QUESTION_LABEL = "Choose from the 24 competences below, the 10 competences "
            + "you think they are well developed in you.";

    private static final int COMPETENCES_TO_SELECT = 10;

    public CadtGenerator(WebformsClient webformsClient) {
        super(webformsClient);
    }


    public FormResult generateForm(LocalDateTime creationDate) {
        return generateForm(getFormLabel(), getFormVersion(), null, 0, 0, 0, creationDate);
    }


    public String getFormLabel() {
        return FORM_LABEL;
    }

    public int getFormVersion() {
        return FORM_VERSION;
    }

    @Override
    protected void populateForm(FormResult form, String formLabel, int formVersion, Long organizationId,
                                int probabilityBadAnswers, int probabilityGoodAnswers, int probabilityNormalAnswers) {
        try {
            final CadtValues cadtValues = new CadtValues();

            //Archetypes
            final CategoryResult archetypesCategory = new CategoryResult();
            archetypesCategory.setName(ARCHETYPES_CATEGORY_NAME);
            archetypesCategory.setLabel(ARCHETYPES_CATEGORY_LABEL);

            final RepeatableGroupResult archetypesGroup1 = new RepeatableGroupResult();
            archetypesGroup1.setName(ARCHETYPES_GROUP1_NAME);
            archetypesGroup1.setLabel(ARCHETYPES_GROUP1_LABEL);

            final QuestionWithValueResult questionWithValueResult1 = new QuestionWithValueResult();
            questionWithValueResult1.setName(ARCHETYPES_GROUP1_QUESTION1_NAME);
            questionWithValueResult1.setLabel(ARCHETYPES_GROUP1_QUESTION1_LABEL);
            questionWithValueResult1.addQuestionValues(cadtValues.drawInspirationCard().name().toLowerCase());

            final QuestionWithValueResult questionWithValueResult2 = new QuestionWithValueResult();
            questionWithValueResult2.setName(ARCHETYPES_GROUP1_QUESTION2_NAME);
            questionWithValueResult2.setLabel(ARCHETYPES_GROUP1_QUESTION2_LABEL);
            questionWithValueResult2.addQuestionValues(cadtValues.drawInspirationCard().name().toLowerCase());

            final QuestionWithValueResult questionWithValueResult3 = new QuestionWithValueResult();
            questionWithValueResult3.setName(ARCHETYPES_GROUP1_QUESTION3_NAME);
            questionWithValueResult3.setLabel(ARCHETYPES_GROUP1_QUESTION3_LABEL);
            questionWithValueResult3.addQuestionValues(cadtValues.drawInspirationCard().name().toLowerCase());

            final RepeatableGroupResult archetypesGroup2 = new RepeatableGroupResult();
            archetypesGroup2.setName(ARCHETYPES_GROUP2_NAME);
            archetypesGroup2.setLabel(ARCHETYPES_GROUP2_LABEL);

            final QuestionWithValueResult questionWithValueResult4 = new QuestionWithValueResult();
            questionWithValueResult4.setName(ARCHETYPES_GROUP2_QUESTION1_NAME);
            questionWithValueResult4.setLabel(ARCHETYPES_GROUP2_QUESTION1_LABEL);
            questionWithValueResult4.addQuestionValues(cadtValues.drawStructureCard().name().toLowerCase());

            final QuestionWithValueResult questionWithValueResult5 = new QuestionWithValueResult();
            questionWithValueResult5.setName(ARCHETYPES_GROUP2_QUESTION2_NAME);
            questionWithValueResult5.setLabel(ARCHETYPES_GROUP2_QUESTION2_LABEL);
            questionWithValueResult5.addQuestionValues(cadtValues.drawStructureCard().name().toLowerCase());

            final QuestionWithValueResult questionWithValueResult6 = new QuestionWithValueResult();
            questionWithValueResult6.setName(ARCHETYPES_GROUP2_QUESTION3_NAME);
            questionWithValueResult6.setLabel(ARCHETYPES_GROUP2_QUESTION3_LABEL);
            questionWithValueResult6.addQuestionValues(cadtValues.drawStructureCard().name().toLowerCase());


            archetypesGroup1.addChild(questionWithValueResult1);
            archetypesGroup1.addChild(questionWithValueResult2);
            archetypesGroup1.addChild(questionWithValueResult3);

            archetypesGroup2.addChild(questionWithValueResult4);
            archetypesGroup2.addChild(questionWithValueResult5);
            archetypesGroup2.addChild(questionWithValueResult6);

            archetypesCategory.addChild(archetypesGroup1);
            archetypesCategory.addChild(archetypesGroup2);

            form.addChild(archetypesCategory);

            // Competences
            final CategoryResult competencesCategory = new CategoryResult();
            competencesCategory.setName(COMPETENCES_CATEGORY_NAME);
            competencesCategory.setLabel(COMPETENCES_CATEGORY_LABEL);

            final QuestionWithValueResult questionCompetences = new QuestionWithValueResult();
            questionCompetences.setName(COMPETENCES_QUESTION_NAME);
            questionCompetences.setLabel(COMPETENCES_QUESTION_LABEL);
            for (Competence competence : cadtValues.selectCompetence(COMPETENCES_TO_SELECT)) {
                questionCompetences.addQuestionValues(competence.convertToAnswer());
            }

            competencesCategory.addChild(questionCompetences);
            form.addChild(competencesCategory);

        } catch (Exception e) {
            DataTideLogger.errorMessage(this.getClass(), e);
        }
    }

    @Override
    protected String getTemplate(String formLabel, int formVersion, Long organizationId) {
        //Template is generated on the fly.
        return null;
    }

}
