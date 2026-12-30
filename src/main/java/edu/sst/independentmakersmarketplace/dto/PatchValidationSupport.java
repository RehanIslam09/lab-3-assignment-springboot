package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.ConstraintValidatorContext;

final class PatchValidationSupport {

    private PatchValidationSupport() {
    }

    static boolean validateTrimmedText(
        String fieldValue,
        String propertyName,
        String label,
        int min,
        int max,
        ConstraintValidatorContext context
    ) {
        if (fieldValue == null) {
            addViolation(context, propertyName, label + " must not be null");
            return false;
        }
        String trimmed = fieldValue.trim();
        if (trimmed.isEmpty()) {
            addViolation(context, propertyName, label + " must not be blank");
            return false;
        }
        if (trimmed.length() < min || trimmed.length() > max) {
            addViolation(
                context,
                propertyName,
                label + " must be between " + min + " and " + max + " characters after trimming"
            );
            return false;
        }
        return true;
    }

    static void addViolation(ConstraintValidatorContext context, String propertyName, String message) {
        context.buildConstraintViolationWithTemplate(message)
            .addPropertyNode(propertyName)
            .addConstraintViolation();
    }
}
