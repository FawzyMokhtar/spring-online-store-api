package com.fm.onlinestore.common.validation.validators;

import com.fm.onlinestore.common.validation.constraints.Lowercase;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class LowercaseValidator implements ConstraintValidator<Lowercase, String> {
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        return value.equals(value.toLowerCase());
    }
}
