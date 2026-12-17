package com.example.mlregistry.model;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;

public class DateOfBirthValidator implements ConstraintValidator<ValidDateOfBirth, LocalDate> {

    private static final LocalDate MIN_DATE = LocalDate.of(1900, 1, 1);

    @Override
    public boolean isValid(LocalDate value, ConstraintValidatorContext context) {
        // null est valide : l'obligation de présence se gère avec @NotNull
        if (value == null) {
            return true;
        }
        return !value.isBefore(MIN_DATE) && !value.isAfter(LocalDate.now());
    }
}