package com.realestate.kafkastreams.serde;

import org.apache.kafka.common.serialization.Serde;
import org.apache.kafka.common.serialization.Serdes;

import java.util.HashMap;
import java.util.Map;

/**
 * Utility class to provide Serdes for JSON serialization/deserialization.
 */
public class SerdeProvider {

    /**
     * Creates a Serde for a specific class type.
     *
     * @param clazz The class to create a Serde for
     * @param <T>   The type of the class
     * @return A configured Serde for the specified class
     */
    public static <T> Serde<T> getJsonSerde(Class<T> clazz) {
        Map<String, Object> serdeProps = new HashMap<>();
        serdeProps.put("JsonPOJOClass", clazz);

        JsonPOJOSerializer<T> serializer = new JsonPOJOSerializer<>();
        serializer.configure(serdeProps, false);

        JsonPOJODeserializer<T> deserializer = new JsonPOJODeserializer<>();
        deserializer.configure(serdeProps, false);

        return Serdes.serdeFrom(serializer, deserializer);
    }
}