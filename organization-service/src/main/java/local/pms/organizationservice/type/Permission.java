package local.pms.organizationservice.type;

/**
 * Fine-grained actions that organization-service authorizes on behalf of an organization role.
 * Which role holds which permission is defined in one place: {@link OrganizationRoleType}.
 * <p>
 * Rules that compare the caller's role with another member's role (no granting or removing a
 * higher-ranked member) are not permissions; they use {@link OrganizationRoleType#isAtLeast}.
 */
public enum Permission {

    /** Update the organization's name and description. */
    ORGANIZATION_UPDATE,

    /** Delete the organization. */
    ORGANIZATION_DELETE,

    /** Add members, and remove members other than oneself. */
    MEMBER_MANAGE,

    /** Change an existing member's role. */
    MEMBER_ROLE_CHANGE
}
