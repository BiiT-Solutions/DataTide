package com.biit.datatide.core.tests;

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


import com.biit.datatide.core.TestListener;
import com.biit.datatide.core.cadt.CadtGenerator;
import com.biit.form.exceptions.TooManyResultsFoundException;
import com.biit.form.result.CategoryResult;
import com.biit.form.result.FormResult;
import com.biit.form.result.QuestionWithValueResult;
import com.biit.form.result.RepeatableGroupResult;
import org.springframework.beans.factory.annotation.Autowired;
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

    @Autowired
    private CadtGenerator cadtGenerator;

    @Test
    public void generateCadt() throws TooManyResultsFoundException {
        FormResult formResult = cadtGenerator.generateForm(LocalDateTime.now());
        Assert.assertNotNull(formResult);
        Assert.assertEquals(formResult.getLabel(), "CADT");
        Assert.assertEquals(formResult.getChild(CategoryResult.class, "archetype").getChild(RepeatableGroupResult.class, "inspiration").getChild(QuestionWithValueResult.class, "nhm_card_choice1").getQuestionValues().size(), 1);
        Assert.assertEquals(formResult.getChild(CategoryResult.class, "archetype").getChild(RepeatableGroupResult.class, "inspiration").getChild(QuestionWithValueResult.class, "nhm_card_choice2").getQuestionValues().size(), 1);
        Assert.assertEquals(formResult.getChild(CategoryResult.class, "archetype").getChild(RepeatableGroupResult.class, "inspiration").getChild(QuestionWithValueResult.class, "nhm_card_choice3").getQuestionValues().size(), 1);

        Assert.assertEquals(formResult.getChild(CategoryResult.class, "archetype").getChild(RepeatableGroupResult.class, "structure").getChild(QuestionWithValueResult.class, "nhm_card_choice4").getQuestionValues().size(), 1);
        Assert.assertEquals(formResult.getChild(CategoryResult.class, "archetype").getChild(RepeatableGroupResult.class, "structure").getChild(QuestionWithValueResult.class, "nhm_card_choice5").getQuestionValues().size(), 1);
        Assert.assertEquals(formResult.getChild(CategoryResult.class, "archetype").getChild(RepeatableGroupResult.class, "structure").getChild(QuestionWithValueResult.class, "nhm_card_choice6").getQuestionValues().size(), 1);

        Assert.assertEquals(formResult.getChild(CategoryResult.class, "competency").getChild(QuestionWithValueResult.class, "competency_choice").getQuestionValues().size(), 10);
    }
}
