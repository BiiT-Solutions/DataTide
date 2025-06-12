package com.biit.datatide.core.providers;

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
