package com.fm.onlinestore.common.dtos;

import java.util.LinkedHashMap;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonAnyGetter;

import lombok.Getter;

@Getter
public class ErrorDto {
    private final String error;

    private final Map<String, String> details = new LinkedHashMap<>();

    public ErrorDto(String error) {
        this.error = error;
    }

    public ErrorDto add(String key, String message) {
        details.put(key, message);
        return this;
    }

    // Writes each entry next to "error" instead of nesting it under "details".
    @JsonAnyGetter
    public Map<String, String> getDetails() {
        return details;
    }
}
