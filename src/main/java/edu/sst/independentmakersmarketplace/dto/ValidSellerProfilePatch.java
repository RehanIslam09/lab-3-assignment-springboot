package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = ValidSellerProfilePatchValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidSellerProfilePatch {

    String message() default "Invalid seller profile patch request";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
