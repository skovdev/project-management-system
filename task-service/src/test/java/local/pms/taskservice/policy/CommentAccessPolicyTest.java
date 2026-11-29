package local.pms.taskservice.policy;

import local.pms.taskservice.entity.Comment;

import local.pms.taskservice.type.OrganizationRoleType;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import org.junit.jupiter.params.ParameterizedTest;

import org.junit.jupiter.params.provider.CsvSource;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CommentAccessPolicyTest {

    private final CommentAccessPolicy policy = new CommentAccessPolicy();

    @Test
    @DisplayName("canEdit allows the author")
    void should_allowEdit_when_callerIsAuthor() {
        var authorId = UUID.randomUUID();

        assertThat(policy.canEdit(commentBy(authorId), authorId)).isTrue();
    }

    @Test
    @DisplayName("canEdit denies a non-author; edits have no OWNER/ADMIN override (role is not an input)")
    void should_denyEdit_when_callerIsNotAuthor() {
        assertThat(policy.canEdit(commentBy(UUID.randomUUID()), UUID.randomUUID())).isFalse();
    }

    @ParameterizedTest(name = "author={0}, role={1} -> canDelete={2}")
    @DisplayName("canDelete allows the author or an OWNER/ADMIN, and denies a non-author MEMBER")
    @CsvSource({
            "true,  MEMBER, true",
            "true,  ADMIN,  true",
            "true,  OWNER,  true",
            "false, MEMBER, false",
            "false, ADMIN,  true",
            "false, OWNER,  true"
    })
    void should_decideDeleteAccess_byAuthorAndRole(boolean isAuthor, OrganizationRoleType role, boolean expected) {
        var authorId = UUID.randomUUID();
        var callerId = isAuthor ? authorId : UUID.randomUUID();

        assertThat(policy.canDelete(commentBy(authorId), callerId, role)).isEqualTo(expected);
    }

    private Comment commentBy(UUID authorId) {
        var comment = new Comment();
        comment.setAuthorId(authorId);
        return comment;
    }
}
