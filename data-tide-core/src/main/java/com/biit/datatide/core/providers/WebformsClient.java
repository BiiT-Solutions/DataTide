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

import com.biit.datatide.logger.DataTideLogger;
import com.biit.form.jackson.serialization.ObjectMapperFactory;
import com.biit.rest.client.RestGenericClient;
import com.biit.rest.exceptions.EmptyResultException;
import com.biit.rest.exceptions.InvalidResponseException;
import com.biit.usermanager.client.exceptions.ElementNotFoundException;
import com.biit.usermanager.client.exceptions.InvalidConfigurationException;
import com.biit.usermanager.logger.UserManagerClientLogger;
import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class WebformsClient {

    private final WebformsUrlConstructor webformsUrlConstructor;

    @Value("${webforms.user:#{null}}")
    private String webformsUser;

    @Value("${webforms.password:#{null}}")
    private String webformsPassword;

    public WebformsClient(WebformsUrlConstructor webformsUrlConstructor) {
        this.webformsUrlConstructor = webformsUrlConstructor;
    }

    public String getFormData(FormRequest formRequest) {
        DataTideLogger.debug(this.getClass(), "Requesting form from webforms: " + formRequest);
        try (Response response = RestGenericClient.post(webformsUrlConstructor.getWebformsServerUrl(),
                webformsUrlConstructor.getFormsContent(), ObjectMapperFactory.getObjectMapper().writeValueAsString(formRequest),
                MediaType.APPLICATION_JSON, MediaType.APPLICATION_JSON, webformsUser, webformsPassword, null, null)) {
            DataTideLogger.debug(this.getClass(), "Response obtained from '{}' is '{}'.",
                    webformsUrlConstructor.getWebformsServerUrl() + webformsUrlConstructor.getFormsContent(), response.getStatus());
            if (Objects.equals(response.getStatus(), Response.Status.NOT_FOUND.getStatusCode())) {
                throw new ElementNotFoundException(this.getClass(), "No form with name '"
                        + formRequest.getFormName() + "' and version '"
                        + formRequest.getVersion() + "' on organization '"
                        + formRequest.getOrganizationId() + "' found.");
            }
            return response.readEntity(String.class);
        } catch (JsonProcessingException e) {
            throw new InvalidResponseException(e);
        } catch (EmptyResultException e) {
            throw new ElementNotFoundException(this.getClass(), "No form with name '"
                    + formRequest.getFormName() + "' and version '"
                    + formRequest.getVersion() + "' on organization '"
                    + formRequest.getOrganizationId() + "' found.");
        } catch (InvalidConfigurationException e) {
            UserManagerClientLogger.warning(this.getClass(), e.getMessage());
            return null;
        }
    }


    public static class FormRequest {
        private String formName;
        private Integer version;
        private Long organizationId;

        public FormRequest() {
            super();
        }

        public FormRequest(String formName, Integer version, Long organizationId) {
            this();
            this.formName = formName;
            this.version = version;
            this.organizationId = organizationId;
        }

        public String getFormName() {
            return formName;
        }

        public void setFormName(String formName) {
            this.formName = formName;
        }

        public Integer getVersion() {
            return version;
        }

        public void setVersion(Integer version) {
            this.version = version;
        }

        public Long getOrganizationId() {
            return organizationId;
        }

        public void setOrganizationId(Long organizationId) {
            this.organizationId = organizationId;
        }

        @Override
        public String toString() {
            return "FormDescription{"
                    + "formName='" + formName + '\''
                    + ", version=" + version
                    + ", organizationId=" + organizationId
                    + '}';
        }
    }
}
