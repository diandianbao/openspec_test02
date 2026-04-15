package com.aiplatform.observable.common.log;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.encoder.EncoderBase;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class JsonLogEncoder extends EncoderBase<ILoggingEvent> {

    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final DateTimeFormatter formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    @Override
    public byte[] encode(ILoggingEvent event) {
        try {
            ObjectNode logNode = objectMapper.createObjectNode();
            logNode.put("timestamp", LocalDateTime.now().format(formatter));
            logNode.put("level", event.getLevel().toString());
            logNode.put("logger", event.getLoggerName());
            logNode.put("thread", event.getThreadName());
            logNode.put("message", event.getFormattedMessage());
            logNode.put("application", System.getenv("APPLICATION_NAME") != null ? 
                System.getenv("APPLICATION_NAME") : "observable-service");
            
            if (event.getThrowableProxy() != null) {
                logNode.put("error.class", event.getThrowableProxy().getClassName());
                logNode.put("error.message", event.getThrowableProxy().getMessage());
            }
            
            return (objectMapper.writeValueAsString(logNode) + "\n").getBytes();
        } catch (Exception e) {
            return ("{\"error\": \"Failed to encode log event\"}\n").getBytes();
        }
    }

    @Override
    public byte[] headerBytes() {
        return null;
    }

    @Override
    public byte[] footerBytes() {
        return null;
    }
}
