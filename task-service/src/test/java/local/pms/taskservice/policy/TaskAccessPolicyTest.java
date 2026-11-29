package local.pms.taskservice.policy;

import local.pms.taskservice.entity.Task;

import local.pms.taskservice.type.OrganizationRoleType;

import org.junit.jupiter.api.DisplayName;

import org.junit.jupiter.params.ParameterizedTest;

import org.junit.jupiter.params.provider.CsvSource;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class TaskAccessPolicyTest {

    private final TaskAccessPolicy policy = new TaskAccessPolicy();

    @ParameterizedTest(name = "creator={0}, role={1} -> canModify={2}")
    @DisplayName("canModify allows the creator or an OWNER/ADMIN, and denies a non-creator MEMBER")
    @CsvSource({
            "true,  MEMBER, true",
            "true,  ADMIN,  true",
            "true,  OWNER,  true",
            "false, MEMBER, false",
            "false, ADMIN,  true",
            "false, OWNER,  true"
    })
    void should_decideModifyAccess_byCreatorAndRole(boolean isCreator, OrganizationRoleType role, boolean expected) {
        var creatorId = UUID.randomUUID();
        var callerId = isCreator ? creatorId : UUID.randomUUID();
        var task = new Task();
        task.setUserId(creatorId);

        assertThat(policy.canModify(task, callerId, role)).isEqualTo(expected);
    }
}
