package com.sprintforge.backend.domain.enums;

import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Role applicatif d'un utilisateur.
 * <p>
 * Chaque role porte son propre ensemble de permissions metier. La methode
 * {@link #toAuthorities()} traduit ce role en autorites Spring Security,
 * ce qui evite de dupliquer cette logique dans la couche securite.
 */
public enum Role {

    ADMIN(Set.of("PROJECT_DELETE", "TASK_DELETE", "USER_MANAGE")),
    MANAGER(Set.of("PROJECT_DELETE", "TASK_DELETE")),
    DEVELOPER(Set.of("TASK_UPDATE"));

    private final Set<String> permissions;

    Role(Set<String> permissions) {
        this.permissions = permissions;
    }

    public Set<String> getPermissions() {
        return permissions;
    }

    public boolean hasPermission(String permission) {
        return permissions.contains(permission);
    }

    /**
     * Traduit ce role en autorites Spring Security : un role "ROLE_X" standard,
     * plus une autorite dediee par permission ("PERM_Y"), ce qui permet un controle
     * fin via {@code @PreAuthorize("hasAuthority('PERM_TASK_DELETE')")} en plus du
     * controle classique par role.
     */
    public List<SimpleGrantedAuthority> toAuthorities() {
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + name()));
        permissions.forEach(permission -> authorities.add(new SimpleGrantedAuthority("PERM_" + permission)));
        return authorities;
    }
}
