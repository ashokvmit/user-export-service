package com.sc.user.export.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.sc.user.export.exception.FileProcessingException;
import com.sc.user.export.model.User;
import lombok.extern.slf4j.Slf4j;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;

@Slf4j
public class JsonFileGeneratorUtil {

    private static final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(SerializationFeature.INDENT_OUTPUT);

    public static ByteArrayInputStream generateUserJsonStream(List<User> users) {
        try {
            log.info("Generating JSON stream for {} users", users.size());

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            objectMapper.writeValue(outputStream, users);

            log.info("JSON stream generated successfully ({} bytes)", outputStream.size());
            return new ByteArrayInputStream(outputStream.toByteArray());
        } catch (Exception e) {
            log.error("Failed to generate JSON stream: {}", e.getMessage(), e);
            throw new FileProcessingException("Error while generating user JSON stream", e);
        }
    }
}
