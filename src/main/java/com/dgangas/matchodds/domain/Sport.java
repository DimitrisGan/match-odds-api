package com.dgangas.matchodds.domain;

import com.fasterxml.jackson.annotation.JsonCreator;

import java.util.Arrays;
import java.util.Locale;

public enum Sport {
    FOOTBALL(1),
    BASKETBALL(2);

    private final int code;

    Sport(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    @JsonCreator
    public static Sport parse(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String trimmed = value.trim();
        if (trimmed.chars().allMatch(Character::isDigit)) {
            return fromCode(Integer.parseInt(trimmed));
        }
        try {
            return valueOf(trimmed.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown sport: " + value + " (expected FOOTBALL/1 or BASKETBALL/2)");
        }
    }

    public static Sport fromCode(int code) {
        return Arrays.stream(values())
                .filter(sport -> sport.code == code)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Unknown sport code: " + code));
    }
}
