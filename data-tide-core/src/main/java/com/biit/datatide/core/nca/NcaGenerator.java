package com.biit.datatide.core.nca;


import com.biit.datatide.core.models.FormGenerator;
import com.biit.datatide.core.providers.WebformToBaseForm;
import com.biit.datatide.logger.DataTideLogger;
import com.biit.form.entity.BaseForm;
import com.biit.form.result.random.RandomFormGenerator;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

public class NcaGenerator extends FormGenerator {

    private static final String FORM_LABEL = "NCA";
    private static final Integer FORM_VERSION = 2;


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
            final BaseForm formTemplate = BaseForm.getFromJson(WebformToBaseForm.convert(new String(Files
                    .readAllBytes(Paths.get(getClass().getClassLoader().getResource("forms/NCA_v2.json").toURI())), StandardCharsets.UTF_8)));

            final RandomFormGenerator randomFormGenerator = new RandomFormGenerator(formTemplate);
            randomFormGenerator.addChildren(getForm(), formTemplate);
        } catch (Exception e) {
            DataTideLogger.errorMessage(this.getClass(), e);
        }
    }


}
