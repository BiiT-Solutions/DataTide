package com.biit.datatide.core.kafka;


import com.biit.form.result.FormResult;
import com.biit.kafka.events.KafkaEventTemplate;
import com.biit.kafka.logger.EventsLogger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class FormEventSender {

    @Value("${spring.kafka.send.topic:}")
    private String sendTopic;

    private final KafkaEventTemplate kafkaTemplate;

    private final EventConverter eventConverter;

    public FormEventSender(@Autowired(required = false) KafkaEventTemplate kafkaTemplate, EventConverter eventConverter) {
        this.kafkaTemplate = kafkaTemplate;
        this.eventConverter = eventConverter;
    }

    public void sendFormResultEvents(FormResult formResult, String executedBy, String organization, UUID sessionId) {
        EventsLogger.debug(this.getClass().getName(), "Preparing for sending events...");
        if (kafkaTemplate != null && sendTopic != null && !sendTopic.isEmpty()) {
            //Send the complete svg as an event.
            kafkaTemplate.send(sendTopic, eventConverter.getFormEvent(formResult, executedBy, organization, sessionId));
            EventsLogger.debug(this.getClass().getName(), "Event with form '{}' from '{}' send!",
                    formResult.getLabel(), executedBy);
        } else {
            EventsLogger.warning(this.getClass().getName(), "Send topic not defined!");
        }
    }
}
