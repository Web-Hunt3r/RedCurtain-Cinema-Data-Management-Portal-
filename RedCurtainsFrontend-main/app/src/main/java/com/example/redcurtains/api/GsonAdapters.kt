package com.example.redcurtains.api

import com.google.gson.*
import java.lang.reflect.Type
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Custom Gson adapter for LocalDateTime
 * Handles serialization and deserialization of LocalDateTime objects
 */
class LocalDateTimeAdapter : JsonSerializer<LocalDateTime>, JsonDeserializer<LocalDateTime> {
    
    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
    
    override fun serialize(
        src: LocalDateTime?,
        typeOfSrc: Type?,
        context: JsonSerializationContext?
    ): JsonElement {
        return JsonPrimitive(src?.format(formatter))
    }
    
    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?
    ): LocalDateTime? {
        return try {
            json?.asString?.let { LocalDateTime.parse(it, formatter) }
        } catch (e: Exception) {
            null
        }
    }
}

/**
 * Custom Gson adapter for nullable LocalDateTime
 */
class NullableLocalDateTimeAdapter : JsonSerializer<LocalDateTime?>, JsonDeserializer<LocalDateTime?> {
    
    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
    
    override fun serialize(
        src: LocalDateTime?,
        typeOfSrc: Type?,
        context: JsonSerializationContext?
    ): JsonElement {
        return if (src != null) {
            JsonPrimitive(src.format(formatter))
        } else {
            JsonNull.INSTANCE
        }
    }
    
    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?
    ): LocalDateTime? {
        return try {
            if (json?.isJsonNull == true) {
                null
            } else {
                json?.asString?.let { LocalDateTime.parse(it, formatter) }
            }
        } catch (e: Exception) {
            null
        }
    }
} 