package local.pms.taskservice.type;

/**
 * Fine-grained actions that task-service authorizes on behalf of an organization role.
 * Which role holds which permission is defined in one place: {@link OrganizationRoleType}.
 */
public enum Permission {

    /** Update or delete a task the caller did not create. */
    TASK_MODIFY_ANY,

    /** Delete a comment the caller did not write (moderation). */
    COMMENT_DELETE_ANY
}
