package local.pms.taskservice.policy;

import local.pms.taskservice.entity.Task;

import local.pms.taskservice.type.Permission;
import local.pms.taskservice.type.OrganizationRoleType;

import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Authorization rules for tasks. Pure decisions only: no I/O and no exceptions. Callers first
 * establish organization membership (which yields {@code role}), then ask this policy whether the
 * specific action is allowed and translate a denial into their own exception.
 */
@Component
public class TaskAccessPolicy {

    /**
     * A task may be updated or deleted by its creator, or by an OWNER/ADMIN of its organization.
     *
     * @param task   the task being modified
     * @param userId the authenticated caller
     * @param role   the caller's role in the task's organization
     * @return {@code true} if the caller may modify the task
     */
    public boolean canModify(Task task, UUID userId, OrganizationRoleType role) {
        return task.getUserId().equals(userId) || role.hasPermission(Permission.TASK_MODIFY_ANY);
    }
}
