package local.pms.projectservice.type;

/**
 * Fine-grained actions that project-service authorizes on behalf of an organization role.
 * Which role holds which permission is defined in one place: {@link OrganizationRoleType}.
 */
public enum Permission {

    /** Create, update or delete projects in an organization. */
    PROJECT_MANAGE
}
