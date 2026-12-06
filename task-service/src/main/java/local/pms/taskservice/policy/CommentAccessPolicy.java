package local.pms.taskservice.policy;

import local.pms.taskservice.entity.Comment;

import local.pms.taskservice.type.Permission;
import local.pms.taskservice.type.OrganizationRoleType;

import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Authorization rules for task comments. Pure decisions only: no I/O and no exceptions. Callers
 * first establish organization membership (which yields {@code role}), then ask this policy
 * whether the specific action is allowed and translate a denial into their own exception.
 */
@Component
public class CommentAccessPolicy {

    /**
     * Only the author may edit a comment; organization managers get no override here.
     *
     * @param comment the comment being edited
     * @param userId  the authenticated caller
     * @return {@code true} if the caller may edit the comment
     */
    public boolean canEdit(Comment comment, UUID userId) {
        return comment.getAuthorId().equals(userId);
    }

    /**
     * A comment may be deleted by its author, or by an OWNER/ADMIN of the task's organization
     * (moderation).
     *
     * @param comment the comment being deleted
     * @param userId  the authenticated caller
     * @param role    the caller's role in the task's organization
     * @return {@code true} if the caller may delete the comment
     */
    public boolean canDelete(Comment comment, UUID userId, OrganizationRoleType role) {
        return canEdit(comment, userId) || role.hasPermission(Permission.COMMENT_DELETE_ANY);
    }
}
