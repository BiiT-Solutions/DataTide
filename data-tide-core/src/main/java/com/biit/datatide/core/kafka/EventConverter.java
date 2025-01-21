package com.biit.datatide.core.kafka;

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
