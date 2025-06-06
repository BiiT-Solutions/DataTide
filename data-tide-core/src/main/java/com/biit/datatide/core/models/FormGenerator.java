package com.biit.datatide.core.models;

import com.biit.datatide.logger.DataTideLogger;
import com.biit.form.result.FormResult;
import com.biit.persistence.entity.exceptions.FieldTooLongException;

import java.sql.Timestamp;
import java.time.LocalDateTime;

public abstract class FormGenerator {

    private final FormResult form;

    protected FormGenerator() {
        this.form = new FormResult();
    }

    public void generateForm(LocalDateTime creationTime) {
        initForm(creationTime);
        populateForm();
    }

    public FormResult getForm() {
        return form;
    }

    public String toJson() {
        return form.toJson();
    }

    public abstract String getFormLabel();

    public abstract int getFormVersion();

    private void initForm(LocalDateTime creationTime) {
        try {
            form.setUpdateTime();
            form.setLabel(getFormLabel());
            form.setVersion(getFormVersion());
            form.setCreationTime(Timestamp.valueOf(creationTime));
        } catch (FieldTooLongException e) {
            DataTideLogger.errorMessage(this.getClass(), e);
        }
    }

    protected abstract void populateForm();
}
