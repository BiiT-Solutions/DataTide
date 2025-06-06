package com.biit.datatide.core.tests;

import com.biit.datatide.core.TestListener;
import com.biit.datatide.core.cadt.CadtGenerator;
import com.biit.datatide.core.nca.NcaGenerator;
import com.biit.form.exceptions.TooManyResultsFoundException;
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


    @Test
    public void generateNca() throws TooManyResultsFoundException {
        NcaGenerator ncaGenerator = new NcaGenerator();
        ncaGenerator.generateForm(LocalDateTime.now());
        Assert.assertNotNull(ncaGenerator.getForm());
    }
}
