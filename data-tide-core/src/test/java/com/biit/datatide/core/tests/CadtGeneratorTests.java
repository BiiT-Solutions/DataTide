package com.biit.datatide.core.tests;


import com.biit.datatide.core.TestListener;
import com.biit.datatide.core.cadt.CadtGenerator;
import com.biit.form.exceptions.TooManyResultsFoundException;
import com.biit.form.result.CategoryResult;
import com.biit.form.result.QuestionWithValueResult;
import com.biit.form.result.RepeatableGroupResult;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.time.LocalDateTime;

@SpringBootTest
@Test(groups = {"cadtGeneratorTests"})
@Listeners(TestListener.class)
public class CadtGeneratorTests extends AbstractTestNGSpringContextTests {


    @Test
    public void generateCadt() throws TooManyResultsFoundException {
        CadtGenerator cadtGenerator = new CadtGenerator();
        cadtGenerator.generateForm(LocalDateTime.now());
        Assert.assertNotNull(cadtGenerator.getForm());
        Assert.assertEquals(cadtGenerator.getForm().getLabel(), "CADT");
        Assert.assertEquals(cadtGenerator.getForm().getChild(CategoryResult.class, "archetype").getChild(RepeatableGroupResult.class, "inspiration").getChild(QuestionWithValueResult.class, "nhm_card_choice1").getQuestionValues().size(), 1);
        Assert.assertEquals(cadtGenerator.getForm().getChild(CategoryResult.class, "archetype").getChild(RepeatableGroupResult.class, "inspiration").getChild(QuestionWithValueResult.class, "nhm_card_choice2").getQuestionValues().size(), 1);
        Assert.assertEquals(cadtGenerator.getForm().getChild(CategoryResult.class, "archetype").getChild(RepeatableGroupResult.class, "inspiration").getChild(QuestionWithValueResult.class, "nhm_card_choice3").getQuestionValues().size(), 1);

        Assert.assertEquals(cadtGenerator.getForm().getChild(CategoryResult.class, "archetype").getChild(RepeatableGroupResult.class, "structure").getChild(QuestionWithValueResult.class, "nhm_card_choice4").getQuestionValues().size(), 1);
        Assert.assertEquals(cadtGenerator.getForm().getChild(CategoryResult.class, "archetype").getChild(RepeatableGroupResult.class, "structure").getChild(QuestionWithValueResult.class, "nhm_card_choice5").getQuestionValues().size(), 1);
        Assert.assertEquals(cadtGenerator.getForm().getChild(CategoryResult.class, "archetype").getChild(RepeatableGroupResult.class, "structure").getChild(QuestionWithValueResult.class, "nhm_card_choice6").getQuestionValues().size(), 1);

        Assert.assertEquals(cadtGenerator.getForm().getChild(CategoryResult.class, "competency").getChild(QuestionWithValueResult.class, "competency_choice").getQuestionValues().size(), 10);
    }
}
