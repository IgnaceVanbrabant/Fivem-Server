package com.fivemserver.rpdemo.domain;

/**
 * Canonical role names. Stored in the DB (roles table) and mirrored here so
 * the service layer can reference them without magic strings. The
 * {@code ROLE_} prefix is required by Spring Security's {@code hasRole()}.
 */
public enum RoleName {
    ROLE_USER,
    ROLE_STAFF,
    ROLE_ADMIN
}
