package com.biit.datatide.core.nca;


import com.biit.datatide.core.models.FormGenerator;
import com.biit.datatide.core.providers.WebformToBaseForm;
import com.biit.datatide.logger.DataTideLogger;
import com.biit.form.entity.BaseForm;
import com.biit.form.result.random.RandomFormGenerator;
import com.biit.form.result.random.RandomSelector;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.security.SecureRandom;

public class NcaGenerator extends FormGenerator {

    private static final String FORM_LABEL = "NCA";
    private static final Integer FORM_VERSION = 2;
    private static final Integer PROBABILITY_BAD_ANSWERS = 10;
    private static final Integer PROBABILITY_GOOD_ANSWERS = 60;
    private static final Integer PROBABILITY_NORMAL_ANSWERS = 30;
    private static final SecureRandom RANDOM = new SecureRandom();

    //Higher value makes more possible to select extreme answers.
    private static final int RANDOM_ANSWERS_RATIO = 10;


    public NcaGenerator() {
        super();
    }


    @Override
    public String getFormLabel() {
        return FORM_LABEL;
    }


    @Override
    public int getFormVersion() {
        return FORM_VERSION;
    }


    @Override
    protected void populateForm() {
        try {
            final BaseForm formTemplate = BaseForm.getFromJson(WebformToBaseForm.convert(Files
                    .readString(Paths.get(getClass().getClassLoader().getResource("forms/NCA_v2.json").toURI()))));

            final RandomSelector randomSelector;
            //Answer with higher indexes, have better values.
            final int value = RANDOM.nextInt(PROBABILITY_BAD_ANSWERS + PROBABILITY_GOOD_ANSWERS + PROBABILITY_NORMAL_ANSWERS);
            if (value < PROBABILITY_BAD_ANSWERS) {
                randomSelector = RandomSelector.FIRST;
            } else if (value < PROBABILITY_GOOD_ANSWERS + PROBABILITY_BAD_ANSWERS) {
                randomSelector = RandomSelector.LATEST;
            } else {
                randomSelector = RandomSelector.NORMAL_DISTRIBUTION;
            }
            DataTideLogger.debug(this.getClass().getSimpleName(), "Random selector: " + randomSelector);
            final RandomFormGenerator randomFormGenerator = new RandomFormGenerator(formTemplate, randomSelector, RANDOM_ANSWERS_RATIO);
            randomFormGenerator.addChildren(getForm(), formTemplate);
        } catch (Exception e) {
            DataTideLogger.errorMessage(this.getClass(), e);
        }
    }


}
