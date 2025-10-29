package com.biit.datatide.core.kafka;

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

import com.biit.form.result.FormResult;
import com.biit.kafka.events.Event;
import com.biit.kafka.events.EventCustomProperties;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class EventConverter {
    private static final String FORM_VARIABLE_EVENT_TYPE = "FormResult";
    private static final String EVENT_SUBJECT = "SUBMITTED";

    public Event getFormEvent(FormResult formResult, String executedBy, String organization, UUID sessionId) {
        final Event event = new Event(formResult);
        event.setCreatedBy(executedBy);
        event.setMessageId(UUID.randomUUID());
        event.setSubject(EVENT_SUBJECT);
        event.setContentType(MediaType.APPLICATION_JSON_VALUE);
        event.setCreatedAt(LocalDateTime.now());
        event.setReplyTo(formResult.getName());
        event.setTenant(null);
        event.setTag(formResult.getLabel());
        event.setSessionId(sessionId);
        event.setOrganization(organization);
        event.setCustomProperty(EventCustomProperties.FACT_TYPE, FORM_VARIABLE_EVENT_TYPE);
        return event;
    }
}
