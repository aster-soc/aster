package site.remlit.aster.common.util

import kotlinx.serialization.json.*

/**
 * Extracts a string from a JsonElement
 *
 * @return Extracted string or null
 * */
inline fun extractString(item: () -> JsonElement?): String? =
	when (val item = item()) {
		is JsonArray -> item.first().jsonPrimitive.toString()
		is JsonPrimitive -> item.jsonPrimitive.contentOrNull
		else -> null
	}

/**
 * Extracts a boolean from a JsonElement
 *
 * @return Extracted boolean or null
 * */
inline fun extractBoolean(item: () -> JsonElement?): Boolean? =
	when (val item = item()) {
		is JsonArray -> item.first().jsonPrimitive.booleanOrNull
		is JsonPrimitive -> item.jsonPrimitive.booleanOrNull
		else -> null
	}

/**
 * Extracts a JsonArray from a JsonElement
 *
 * @return Extracted JsonArray or null
 * */
inline fun extractArray(item: () -> JsonElement?): JsonArray? = item() as? JsonArray

/**
 * Extracts a JsonObject from a JsonElement
 *
 * @return Extracted JsonObject or null
 * */
inline fun extractObject(item: () -> JsonElement?): JsonObject? = item()?.jsonObject
