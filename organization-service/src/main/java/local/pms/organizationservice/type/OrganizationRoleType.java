package local.pms.organizationservice.type;

import java.util.Set;

/**
 * Role of a member within an organization. The authoritative definition: task-service and
 * project-service keep local mirrors of this enum.
 * <p>
 * This enum is also the single role-to-permission map for organization-service: authorization
 * checks must ask {@link #hasPermission(Permission)} rather than comparing role levels, except for
 * rules that compare two members' roles (see {@link #isAtLeast}).
 */
public enum OrganizationRoleType {
    OWNER(Permission.ORGANIZATION_UPDATE, Permission.ORGANIZATION_DELETE,
            Permission.MEMBER_MANAGE, Permission.MEMBER_ROLE_CHANGE),
    ADMIN(Permission.ORGANIZATION_UPDATE, Permission.MEMBER_MANAGE),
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
