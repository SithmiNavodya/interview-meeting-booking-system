package com.gamage.booking.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Supported booking slot categories.
 */
public enum BookingType {
    INTERVIEW("Interview"),
    MEETING("Meeting");

    private final String displayName;

    BookingType(String displayName) {
        this.displayName = displayName;
    }

    @JsonValue
    public String getDisplayName() {
        return displayName;
    }

    @JsonCreator
    public static BookingType fromValue(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String normalized = value.trim().toUpperCase();
        for (BookingType type : values()) {
            if (type.name().equals(normalized) || type.displayName.toUpperCase().equals(normalized)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Booking type must be 'Interview' or 'Meeting'");
    }
}
