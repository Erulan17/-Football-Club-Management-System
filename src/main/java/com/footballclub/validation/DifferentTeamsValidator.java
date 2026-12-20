package com.footballclub.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/** Checks the {@link DifferentTeams} rule. Missing ids are reported by @NotNull, not here. */
public class DifferentTeamsValidator implements ConstraintValidator<DifferentTeams, HasTeams> {

    @Override
    public boolean isValid(HasTeams value, ConstraintValidatorContext context) {
        if (value == null || value.getHomeTeamId() == null || value.getAwayTeamId() == null) {
            return true;
        }
        boolean valid = !value.getHomeTeamId().equals(value.getAwayTeamId());
        if (!valid) {
            // attach the error to the awayTeamId field so the form shows it next to that select
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate(context.getDefaultConstraintMessageTemplate())
                    .addPropertyNode("awayTeamId")
                    .addConstraintViolation();
        }
        return valid;
    }
}
