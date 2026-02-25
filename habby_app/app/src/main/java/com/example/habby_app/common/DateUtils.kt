package com.example.habby_app.util

import java.util.Locale

/**
 * Simple utilities to normalize and display dates sent to or received from the backend.
 * The backend expects a DATE in the format yyyy-MM-dd (without timezone).
 */
object DateUtils {

    private val DATE_REGEX = Regex("^\\d{4}-\\d{2}-\\d{2}$")

    /**
     * Accepts possible values: "2005-05-15", "2005-05-15T00:00:00.000Z", "2005-05-15T00:00:00",
     * or null/empty. Always returns only the yyyy-MM-dd part if valid; if not parsable, returns null.
     */
    fun normalizeDateInput(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        val trimmed = raw.trim()
        // If it contains 'T', keep only the part before it
        val candidate = if ('T' in trimmed) trimmed.substringBefore('T') else trimmed
        return if (DATE_REGEX.matches(candidate)) candidate else null
    }

    /**
     * To display only the date part in the UI, even if we internally have ISO format.
     */
    fun displayDate(raw: String?): String {
        if (raw.isNullOrBlank()) return ""
        val candidate = if ('T' in raw) raw.substringBefore('T') else raw
        return if (DATE_REGEX.matches(candidate)) candidate else raw
    }
}
