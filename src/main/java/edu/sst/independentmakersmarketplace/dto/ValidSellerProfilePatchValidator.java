package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

public class ValidSellerProfilePatchValidator
    implements ConstraintValidator<ValidSellerProfilePatch, SellerProfilePatchRequest> {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$");

    @Override
    public boolean isValid(SellerProfilePatchRequest value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        boolean valid = true;
        context.disableDefaultConstraintViolation();

        if (value.isShopNameProvided()) {
            valid &= PatchValidationSupport.validateTrimmedText(
                value.getShopName(),
                "shopName",
                "Shop name",
                2,
                100,
                context
            );
        }

        if (value.isEmailProvided()) {
            valid &= validateEmail(value.getEmail(), context);
        }

        if (value.isShopDescriptionProvided()) {
            valid &= PatchValidationSupport.validateTrimmedText(
                value.getShopDescription(),
                "shopDescription",
                "Shop description",
                5,
                1000,
                context
            );
        }

        if (value.isTagsProvided() && value.getTags() == null) {
            PatchValidationSupport.addViolation(context, "tags", "Category tags must not be null");
            valid = false;
        }

        return valid;
    }

    private boolean validateEmail(String email, ConstraintValidatorContext context) {
        if (email == null) {
            PatchValidationSupport.addViolation(context, "email", "Contact email must not be null");
            return false;
        }
        if (email.trim().isEmpty()) {
            PatchValidationSupport.addViolation(context, "email", "Contact email must not be blank");
            return false;
        }
        if (email.length() > 254) {
            PatchValidationSupport.addViolation(context, "email", "Contact email must not exceed 254 characters");
            return false;
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            PatchValidationSupport.addViolation(context, "email", "Contact email must be a valid email address");
            return false;
        }
        return true;
    }
}
