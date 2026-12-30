package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class TrimmedSizeValidator implements ConstraintValidator<TrimmedSize, String> {

    private int min;
    private int max;

    @Override
    public void initialize(TrimmedSize constraintAnnotation) {
        this.min = constraintAnnotation.min();
        this.max = constraintAnnotation.max();
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.trim().isEmpty()) {
            // Null and blank values are validated by @NotNull / @NotBlank.
            return true;
        }
        int trimmedLength = value.trim().length();
        return trimmedLength >= min && trimmedLength <= max;
    }
}
