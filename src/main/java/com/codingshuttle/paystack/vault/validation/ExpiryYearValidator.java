package com.codingshuttle.paystack.vault.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Calendar;

public class ExpiryYearValidator implements ConstraintValidator<ExpiryYear, Integer> {

    @Override
    public boolean isValid(Integer inputYear, ConstraintValidatorContext context) {
        if (inputYear == null) {
            return false;
        }

        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        return inputYear >= currentYear;
    }
}
