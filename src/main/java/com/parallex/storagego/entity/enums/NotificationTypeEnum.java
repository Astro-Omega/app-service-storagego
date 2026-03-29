package com.parallex.storagego.entity.enums;

/**
 * Enumeración de tipos de notificaciones
 */
public enum NotificationTypeEnum {
    PRODUCT_ADDED("PRODUCT_ADDED", "Nuevo producto agregado"),
    PRODUCT_REMOVED("PRODUCT_REMOVED", "Producto removido"),
    STOCK_LOW("STOCK_LOW", "Stock bajo de producto"),
    MOVEMENT_CREATED("MOVEMENT_CREATED", "Movimiento de inventario registrado"),
    USER_REGISTERED("USER_REGISTERED", "Nuevo usuario registrado"),
    USER_BANNED("USER_BANNED", "Usuario baneado"),
    REPORT_GENERATED("REPORT_GENERATED", "Reporte generado");

    private final String code;
    private final String description;

    NotificationTypeEnum(String code, String description) {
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

