package local.pms.taskservice.type;

import org.junit.jupiter.api.DisplayName;

import org.junit.jupiter.params.ParameterizedTest;

import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Arrays;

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

    @ParameterizedTest(name = "{0} holds every permission that a lower role holds")
    @DisplayName("A more privileged role never has fewer permissions than a less privileged one")
    @EnumSource(OrganizationRoleType.class)
    void should_holdAllLowerRolePermissions_when_roleIsMorePrivileged(OrganizationRoleType role) {
        Arrays.stream(OrganizationRoleType.values())
                .filter(lower -> role.isAtLeast(lower))
                .forEach(lower -> Arrays.stream(Permission.values())
                        .filter(lower::hasPermission)
                        .forEach(permission -> assertThat(role.hasPermission(permission))
                                .as("%s should hold %s granted to %s", role, permission, lower)
                                .isTrue()));
    }
}
