package com.importease.admin.security;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public final class AuthSession {
    private final String email;
    private final String displayName;
    private final Set<String> roles;
    private final Set<String> permissions;

    public AuthSession(String email, String displayName, Set<String> roles, Set<String> permissions) {
        this.email = email == null ? "" : email;
        this.displayName = displayName == null || displayName.isBlank() ? this.email : displayName;
        this.roles = roles == null ? new HashSet<>() : new HashSet<>(roles);
        this.permissions = permissions == null ? new HashSet<>() : new HashSet<>(permissions);
    }

    public String getEmail() { return email; }
    public String getDisplayName() { return displayName; }
    public Set<String> getRoles() { return Collections.unmodifiableSet(roles); }
    public Set<String> getPermissions() { return Collections.unmodifiableSet(permissions); }

    public boolean hasRole(String role) { return roles.contains(role); }
    public boolean hasAnyRole(String... candidateRoles) {
        for (String r : candidateRoles) if (roles.contains(r)) return true;
        return false;
    }
    public boolean can(String permission) {
        return permissions.contains(permission) || roles.contains("SUPER_ADMIN") || roles.contains("ADMIN");
    }

    public String initials() {
        if (displayName == null || displayName.isBlank()) return "AD";
        String[] parts = displayName.trim().split("\\s+");
        if (parts.length == 1) return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        return (parts[0].substring(0,1) + parts[1].substring(0,1)).toUpperCase();
    }

    public void updatePermissions(Set<String> newPerms) {
        this.permissions.clear();
        if (newPerms != null) {
            this.permissions.addAll(newPerms);
        }
    }
}
