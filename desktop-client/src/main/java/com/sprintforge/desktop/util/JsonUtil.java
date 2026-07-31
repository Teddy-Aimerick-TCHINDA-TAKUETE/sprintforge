package com.sprintforge.desktop.util;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

/**
 * Point unique de configuration de Jackson pour tout le client bureau.
 * Enregistre le module {@code JavaTimeModule} (necessaire pour deserialiser les
 * {@link java.time.Instant} renvoyes par le backend) et ignore les proprietes
 * JSON inconnues, pour rester tolerant a l'evolution future de l'API.
 */
public final class JsonUtil {

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private JsonUtil() {
    }

    public static ObjectMapper mapper() {
        return MAPPER;
    }
}
