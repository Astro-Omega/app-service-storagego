package com.parallex.storagego.entity.enums;

/**
 * Enumeración de roles de usuario disponibles en el sistema
 */
public enum RoleEnum {
    ADMIN("ROLE_ADMIN", "Administrador del sistema"),
    USER("ROLE_USER", "Usuario regular del almacén");

    private final String roleCode;
    private final String description;

    RoleEnum(String roleCode, String description) {
        this.roleCode = roleCode;
        this.description = description;
    }

    public String getRoleCode() {
        return roleCode;
    }

    public String getDescription() {
        return description;
    }
}

