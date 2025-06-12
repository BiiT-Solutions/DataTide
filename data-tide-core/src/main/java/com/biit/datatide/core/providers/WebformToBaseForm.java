package com.biit.datatide.core.providers;

public final class WebformToBaseForm {
    private static final String WEBFORMS_COMPLETEFORM_CLASS = "com.biit.webforms.persistence.entity.CompleteFormView";
    private static final String WEBFORMS_FORM_CLASS = "com.biit.webforms.persistence.entity.Form";
    private static final String WEBFORMS_CATEGORY_CLASS = "com.biit.webforms.persistence.entity.Category";
    private static final String WEBFORMS_GROUP_CLASS = "com.biit.webforms.persistence.entity.Group";
    private static final String WEBFORMS_QUESTION_CLASS = "com.biit.webforms.persistence.entity.Question";
    private static final String WEBFORMS_ANSWER_CLASS = "com.biit.webforms.persistence.entity.Answer";

    private static final String BASE_FORM_CLASS = "com.biit.form.entity.BaseForm";
    private static final String BASE_CATEGORY_CLASS = "com.biit.form.entity.BaseCategory";
    private static final String BASE_GROUP_CLASS = "com.biit.form.entity.BaseRepeatableGroup";
    private static final String BASE_QUESTION_CLASS = "com.biit.form.entity.BaseQuestion";
    private static final String BASE_ANSWER_CLASS = "com.biit.form.entity.BaseAnswer";

    private WebformToBaseForm() {

    }

    public static String convert(String json) {
        if (json == null || json.isEmpty()) {
            return null;
        }
        return json.replace(WEBFORMS_COMPLETEFORM_CLASS, BASE_FORM_CLASS)
                .replace(WEBFORMS_FORM_CLASS, BASE_FORM_CLASS)
                .replace(WEBFORMS_CATEGORY_CLASS, BASE_CATEGORY_CLASS)
                .replace(WEBFORMS_GROUP_CLASS, BASE_GROUP_CLASS)
                .replace(WEBFORMS_QUESTION_CLASS, BASE_QUESTION_CLASS)
                .replace(WEBFORMS_ANSWER_CLASS, BASE_ANSWER_CLASS);
    }
}
