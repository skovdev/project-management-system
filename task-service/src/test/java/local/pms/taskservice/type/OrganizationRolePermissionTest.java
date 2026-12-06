package local.pms.taskservice.type;

import org.junit.jupiter.api.DisplayName;

import org.junit.jupiter.params.ParameterizedTest;

import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class OrganizationRolePermissionTest {

    @ParameterizedTest(name = "{0} + {1} -> {2}")
    @DisplayName("Role-to-permission matrix")
    @CsvSource({
            "OWNER,  TASK_MODIFY_ANY,    true",
            "OWNER,  COMMENT_DELETE_ANY, true",
            "ADMIN,  TASK_MODIFY_ANY,    true",
            "ADMIN,  COMMENT_DELETE_ANY, true",
            "MEMBER, TASK_MODIFY_ANY,    false",
            "MEMBER, COMMENT_DELETE_ANY, false"
    })
    void should_grantPermission_byRole(OrganizationRoleType role, Permission permission, boolean expected) {
        assertThat(role.hasPermission(permission)).isEqualTo(expected);
    }
}
