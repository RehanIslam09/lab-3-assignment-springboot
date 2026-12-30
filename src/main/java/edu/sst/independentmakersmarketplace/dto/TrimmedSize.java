package edu.sst.independentmakersmarketplace.dto;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Documented
@Constraint(validatedBy = TrimmedSizeValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.TYPE_USE})
@Retention(RetentionPolicy.RUNTIME)
public @interface TrimmedSize {

    int min() default 0;

    int max() default Integer.MAX_VALUE;

    String message() default "Value length after trimming is invalid";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
