package com.ec.chat_backend.shared.persistence;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.postgresql.util.PGobject;

/**
 * Persists JSON text attributes as PostgreSQL {@code jsonb} values.
 *
 * <p>The converter preserves the JSON text representation when reading values
 * back from the database.
 */
@Converter
public class JsonStringConverter implements AttributeConverter<String, Object> {

    /**
     * Wraps a JSON string in a PostgreSQL {@code jsonb} value for persistence.
     * @param attribute JSON text to persist, or {@code null}
     * @return a PostgreSQL JSONB value, or {@code null} when the attribute is null
     * @throws RuntimeException if the PostgreSQL value cannot be created
     */
    @Override
    public Object convertToDatabaseColumn(String attribute) {
        if (attribute == null) return null;
        try {
            PGobject pg = new PGobject();
            pg.setType("jsonb");
            pg.setValue(attribute);
            return pg;
        } catch (Exception e) {
            throw new RuntimeException("Failed to convert JSON string to PGobject", e);
        }
    }

    /**
     * Converts the database JSONB value back to its textual representation.
     * @param dbData database value to convert, or {@code null}
     * @return JSON text, or {@code null} when the database value is null
     */
    @Override
    public String convertToEntityAttribute(Object dbData) {
        if (dbData == null) return null;
        return dbData.toString();
    }
}
