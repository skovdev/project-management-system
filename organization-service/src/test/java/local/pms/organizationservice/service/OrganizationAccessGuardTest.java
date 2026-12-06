package local.pms.organizationservice.service;

import local.pms.organizationservice.config.jwt.JwtTokenProvider;

import local.pms.organizationservice.entity.OrganizationMember;

import local.pms.organizationservice.exception.OrganizationAccessDeniedException;

import local.pms.organizationservice.repository.OrganizationMemberRepository;

import local.pms.organizationservice.service.impl.OrganizationAccessGuard;

import local.pms.organizationservice.type.OrganizationRoleType;
import local.pms.organizationservice.type.Permission;

import org.junit.jupiter.api.DisplayName;

import org.junit.jupiter.params.ParameterizedTest;

import org.junit.jupiter.params.provider.CsvSource;

import org.mockito.Mockito;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OrganizationAccessGuardTest {

    private final OrganizationAccessGuard guard = new OrganizationAccessGuard(
            Mockito.mock(OrganizationMemberRepository.class),
            Mockito.mock(TokenService.class),
            Mockito.mock(JwtTokenProvider.class));

    @ParameterizedTest(name = "{0} requires {1} -> allowed={2}")
    @DisplayName("requirePermission allows a role holding the permission and denies one without it")
    @CsvSource({
            "OWNER,  ORGANIZATION_DELETE, true",
            "ADMIN,  ORGANIZATION_DELETE, false",
            "MEMBER, ORGANIZATION_DELETE, false",
            "ADMIN,  MEMBER_MANAGE,       true",
            "MEMBER, MEMBER_MANAGE,       false"
    })
    void should_decideAccess_byRolePermission(OrganizationRoleType role, Permission permission, boolean allowed) {
        var member = new OrganizationMember();
        member.setUserId(UUID.randomUUID());
        member.setRole(role);
        var organizationId = UUID.randomUUID();

        if (allowed) {
            assertThatCode(() -> guard.requirePermission(organizationId, member, permission)).doesNotThrowAnyException();
        } else {
            assertThatThrownBy(() -> guard.requirePermission(organizationId, member, permission))
                    .isInstanceOf(OrganizationAccessDeniedException.class);
        }
    }
}
