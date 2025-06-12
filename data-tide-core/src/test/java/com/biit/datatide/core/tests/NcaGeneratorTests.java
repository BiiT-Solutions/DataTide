package com.biit.datatide.core.tests;

import com.biit.datatide.core.TestListener;
import com.biit.datatide.core.models.FormGenerator;
import com.biit.form.result.FormResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.time.LocalDateTime;

@SpringBootTest
@Test(groups = {"ncaGeneratorTests"})
@Listeners(TestListener.class)
public class NcaGeneratorTests extends AbstractTestNGSpringContextTests {
    private static final String FORM_LABEL = "NCA";
    private static final int FORM_VERSION = 2;

    @Autowired
    private FormGenerator formGenerator;


    @Test
    public void generateNca() {
        final FormResult formResult = formGenerator.generateForm(FORM_LABEL, FORM_VERSION, null, 20, 20, 20, LocalDateTime.now());
        Assert.assertNotNull(formResult);
        Assert.assertNotNull(formResult.getChild("Culture", "CultureStatements", "RoomForInitiative"));
    }
}
