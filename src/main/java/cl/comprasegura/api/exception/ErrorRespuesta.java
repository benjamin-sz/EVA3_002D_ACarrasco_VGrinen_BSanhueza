package cl.comprasegura.api.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.Map;

/** Formato unico de error para toda la API. "errores" trae el detalle por campo en validaciones. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorRespuesta(int status, String mensaje, Map<String, String> errores, Instant timestamp) {

    public static ErrorRespuesta de(int status, String mensaje) {
        return new ErrorRespuesta(status, mensaje, null, Instant.now());
    }

    public static ErrorRespuesta de(int status, String mensaje, Map<String, String> errores) {
        return new ErrorRespuesta(status, mensaje, errores, Instant.now());
    }
}
