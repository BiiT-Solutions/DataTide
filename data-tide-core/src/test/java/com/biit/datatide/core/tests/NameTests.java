package com.biit.datatide.core.tests;

import com.biit.datatide.core.TestListener;
import com.biit.datatide.core.providers.NameProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

@SpringBootTest
@Test(groups = {"nameTests"})
@Listeners(TestListener.class)
public class NameTests extends AbstractTestNGSpringContextTests {

    @Autowired
    private NameProvider nameProvider;

    @Test
    public void maleNames(){
        Assert.assertFalse(nameProvider.getMaleNames().isEmpty());
    }

    @Test
    public void femaleNames(){
        Assert.assertFalse(nameProvider.getFemaleNames().isEmpty());
    }

    @Test
    public void lastNames(){
        Assert.assertFalse(nameProvider.getLastNames().isEmpty());
    }


}