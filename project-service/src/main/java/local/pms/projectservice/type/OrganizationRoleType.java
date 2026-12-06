package local.pms.projectservice.type;

import java.util.Set;

/**
 * Local mirror of organization-service's role enum (OWNER/ADMIN/MEMBER).
 * Cross-service contracts are duplicated rather than shared in this codebase.
 * <p>
 * This enum is also the single role-to-permission map for project-service: authorization checks
 * must ask {@link #hasPermission(Permission)} rather than comparing role levels.
 */
public enum OrganizationRoleType {
    OWNER(Permission.PROJECT_MANAGE),
    ADMIN(Permission.PROJECT_MANAGE),
    MEMBER();

    private final Set<Permission> permissions;

    OrganizationRoleType(Permission... permissions) {
        this.permissions = Set.of(permissions);
    }

    /**
     * @param permission the action being authorized
     * @return {@code true} if this role is granted the permission
     */
    public boolean hasPermission(Permission permission) {
        return permissions.contains(permission);
    }

    /**
     * Declaration order above is privilege order (OWNER highest, MEMBER lowest), so a lower
     * ordinal means a more privileged role.
     */
    public boolean isAtLeast(OrganizationRoleType required) {
        return this.ordinal() <= required.ordinal();
    }
}
