package cl.comprasegura.api.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class RutValidator implements ConstraintValidator<RutValido, String> {

    @Override
    public boolean isValid(String valor, ConstraintValidatorContext context) {
        // null se controla con @NotBlank; aqui solo se valida el contenido
        return valor == null || RutUtil.esValido(valor);
    }
}
