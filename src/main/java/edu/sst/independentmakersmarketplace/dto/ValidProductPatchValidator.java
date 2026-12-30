package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class ValidProductPatchValidator implements ConstraintValidator<ValidProductPatch, ProductPatchRequest> {

    @Override
    public boolean isValid(ProductPatchRequest value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        boolean valid = true;
        context.disableDefaultConstraintViolation();

        if (value.isNameProvided()) {
            valid &= PatchValidationSupport.validateTrimmedText(
                value.getName(),
                "name",
                "Product name",
                2,
                100,
                context
            );
        }

        if (value.isDescriptionProvided()) {
            valid &= PatchValidationSupport.validateTrimmedText(
                value.getDescription(),
                "description",
                "Product description",
                5,
                1000,
                context
            );
        }

        if (value.isTagsProvided() && value.getTags() == null) {
            PatchValidationSupport.addViolation(context, "tags", "Category tags must not be null");
            valid = false;
        }

        if (value.isOwnerIdProvided()) {
            Long ownerId = value.getOwnerId();
            if (ownerId == null) {
                PatchValidationSupport.addViolation(context, "ownerId", "Owner ID must not be null");
                valid = false;
            } else if (ownerId <= 0) {
                PatchValidationSupport.addViolation(context, "ownerId", "Owner ID must be a positive integer");
                valid = false;
            }
        }

        return valid;
    }
}
