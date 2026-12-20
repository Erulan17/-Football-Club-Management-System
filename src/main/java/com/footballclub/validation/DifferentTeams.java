package com.footballclub.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Custom class-level Bean Validation constraint: the home team and the away team
 * of a match must be different. Used on MatchForm.
 */
@Documented
@Constraint(validatedBy = DifferentTeamsValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface DifferentTeams {

    String message() default "Home team and away team must be different";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
