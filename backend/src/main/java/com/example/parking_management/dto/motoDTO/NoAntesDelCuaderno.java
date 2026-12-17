package com.example.parking_management.dto.motoDTO;

import jakarta.validation.Constraint;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import jakarta.validation.Payload;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;
import java.time.LocalDate;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

// D55: la entrada más antigua del cuaderno es de enero de 2025; una fecha anterior es un año mal escrito (0026, 2002).
// Una fecha vacía no la rechaza esta regla sino @NotNull.
@Documented
@Constraint(validatedBy = NoAntesDelCuaderno.Revisa.class)
@Target(FIELD)
@Retention(RUNTIME)
public @interface NoAntesDelCuaderno {

    String message() default "la fecha no puede ser anterior a enero de 2025";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    class Revisa implements ConstraintValidator<NoAntesDelCuaderno, LocalDate> {
        private static final LocalDate PRIMERA_ENTRADA = LocalDate.of(2025, 1, 1);

        @Override
        public boolean isValid(LocalDate fecha, ConstraintValidatorContext contexto) {
            return fecha == null || !fecha.isBefore(PRIMERA_ENTRADA);
        }
    }
}
