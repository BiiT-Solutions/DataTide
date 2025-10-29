package com.biit.datatide.core.providers;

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

import com.biit.usermanager.client.exceptions.InvalidConfigurationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class WebformsUrlConstructor {

    @Value("${webforms.server.url:#{null}}")
    private String webformsServerUrl;

    public String getWebformsServerUrl() {
        if (webformsServerUrl == null) {
            throw new InvalidConfigurationException(this.getClass(), "Value 'webforms.server.url' not set on 'application.properties'!");
        }
        return webformsServerUrl;
    }

    public String getFormsContent() {
        return "/rest/forms/json";
    }
}
