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
