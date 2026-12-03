package com.ahmadisyraf39.spabs_v2.player.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.when;

import com.ahmadisyraf39.spabs_v2.membership.entity.CoachTeam;
import com.ahmadisyraf39.spabs_v2.membership.entity.PlayerParent;
import com.ahmadisyraf39.spabs_v2.membership.entity.PlayerTeam;
import com.ahmadisyraf39.spabs_v2.membership.entity.enums.CoachTeamStatus;
import com.ahmadisyraf39.spabs_v2.membership.entity.enums.PlayerTeamStatus;
import com.ahmadisyraf39.spabs_v2.membership.repository.CoachTeamRepository;
import com.ahmadisyraf39.spabs_v2.membership.repository.PlayerParentRepository;
import com.ahmadisyraf39.spabs_v2.membership.repository.PlayerTeamRepository;
import com.ahmadisyraf39.spabs_v2.player.entity.Player;
import com.ahmadisyraf39.spabs_v2.security.UserPrincipal;
import com.ahmadisyraf39.spabs_v2.team.entity.Team;
import com.ahmadisyraf39.spabs_v2.user.entity.Coach;
import com.ahmadisyraf39.spabs_v2.user.entity.Parent;
import com.ahmadisyraf39.spabs_v2.user.entity.User;
import com.ahmadisyraf39.spabs_v2.user.entity.enums.UserRole;
import com.ahmadisyraf39.spabs_v2.user.repository.CoachRepository;
import com.ahmadisyraf39.spabs_v2.user.repository.ParentRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

@ExtendWith(MockitoExtension.class)
class PlayerAccessServiceTest {

    @Mock
    private ParentRepository parentRepository;

    @Mock
    private PlayerParentRepository playerParentRepository;

    @Mock
    private CoachRepository coachRepository;

    @Mock
    private CoachTeamRepository coachTeamRepository;

    @Mock
    private PlayerTeamRepository playerTeamRepository;

    @InjectMocks
    private PlayerAccessService playerAccessService;

    @Test
    void assertCanView_admin_isAllowedForAnyPlayer() {
        assertThatCode(() -> playerAccessService.assertCanView(principal(UserRole.ADMIN, 1L), 99L))
                .doesNotThrowAnyException();
    }

    @Test
    void assertCanView_parentOwnChild_isAllowed() {
        givenParentWithChildren(3L, 5L);

        assertThatCode(() -> playerAccessService.assertCanView(principal(UserRole.PARENT, 3L), 5L))
                .doesNotThrowAnyException();
    }

    @Test
    void assertCanView_parentOtherChild_isDenied() {
        givenParentWithChildren(3L, 5L);

        assertThatThrownBy(() -> playerAccessService.assertCanView(principal(UserRole.PARENT, 3L), 6L))
                .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void canViewPersonalContacts_coachOwnTeamPlayer_isTrue() {
        givenCoachInTeams(2L, 10L);
        givenPlayerInTeam(5L, 10L, PlayerTeamStatus.ACTIVE);

        assertThat(playerAccessService.canViewPersonalContacts(principal(UserRole.COACH, 2L), 5L)).isTrue();
    }

    @Test
    void canViewPersonalContacts_coachOtherTeamPlayer_isFalse() {
        givenCoachInTeams(2L, 10L);
        givenPlayerInTeam(6L, 11L, PlayerTeamStatus.ACTIVE);

        assertThat(playerAccessService.canViewPersonalContacts(principal(UserRole.COACH, 2L), 6L)).isFalse();
    }

    @Test
    void canViewPersonalContacts_coachFormerPlayerOfTheirTeam_isFalse() {
        givenCoachInTeams(2L, 10L);
        givenPlayerInTeam(5L, 10L, PlayerTeamStatus.INACTIVE);

        assertThat(playerAccessService.canViewPersonalContacts(principal(UserRole.COACH, 2L), 5L)).isFalse();
    }

    private void givenCoachInTeams(Long userId, Long... teamIds) {
        Coach coach = Coach.builder().id(20L).build();
        when(coachRepository.findByUserId(userId)).thenReturn(Optional.of(coach));
        List<CoachTeam> links = java.util.Arrays.stream(teamIds)
                .<CoachTeam>map(id -> CoachTeam.builder()
                        .team(Team.builder().id(id).build())
                        .status(CoachTeamStatus.ACTIVE)
                        .build())
                .toList();
        when(coachTeamRepository.findByCoachId(20L)).thenReturn(links);
    }

    private void givenPlayerInTeam(Long playerId, Long teamId, PlayerTeamStatus status) {
        PlayerTeam link = PlayerTeam.builder()
                .team(Team.builder().id(teamId).build())
                .status(status)
                .build();
        when(playerTeamRepository.findByPlayerId(playerId)).thenReturn(List.of(link));
    }

    private void givenParentWithChildren(Long userId, Long... childIds) {
        Parent parent = Parent.builder().id(30L).build();
        when(parentRepository.findByUserId(userId)).thenReturn(Optional.of(parent));
        List<PlayerParent> links = (List<PlayerParent>) java.util.Arrays.stream(childIds)
                .map(id -> PlayerParent.builder().player(Player.builder().id(id).build()).build())
                .toList();
        when(playerParentRepository.findByParentId(30L)).thenReturn(links);
    }

    private UserPrincipal principal(UserRole role, Long userId) {
        User user = User.builder()
                .id(userId)
                .email(role + "@spabs.example")
                .fullName("Test " + role)
                .role(role)
                .build();
        return new UserPrincipal(user);
    }
}