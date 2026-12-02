package com.itson.ecommerce.api.model;

public enum Rol {
    USER,
    ADMIN;

    public String getAuthority() {
        return "ROLE_" + name();
    }
}
