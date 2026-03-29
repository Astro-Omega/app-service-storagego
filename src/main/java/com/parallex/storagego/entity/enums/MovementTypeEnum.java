package com.parallex.storagego.entity.enums;

/**
 * Enumeración de tipos de movimientos en el inventario
 */
public enum MovementTypeEnum {
    ENTRADA("ENTRADA", "Producto ingresado al almacén"),
    SALIDA("SALIDA", "Producto sacado del almacén"),
    AJUSTE("AJUSTE", "Ajuste de cantidad por revisión"),
    DEVOLUCIÓN("DEVOLUCIÓN", "Devolución de producto");

    private final String code;
    private final String description;

    MovementTypeEnum(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }
}

