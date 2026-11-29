package cl.comprasegura.api.dto;

/** Expresiones regulares compartidas por los DTO (equivalen a validaciones.js del frontend). */
final class Reglas {

    static final String CORREO = "^[A-Za-z0-9._-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$";

    /** Acepta "912345678", "+56912345678" o "+56 912345678". */
    static final String TELEFONO = "^(\\+?56\\s*)?9[0-9]{8}$";

    /** 8 a 10 caracteres con al menos una mayuscula, una minuscula y un numero. */
    static final String CLAVE = "^(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9]).{8,10}$";

    private Reglas() {
    }
}
