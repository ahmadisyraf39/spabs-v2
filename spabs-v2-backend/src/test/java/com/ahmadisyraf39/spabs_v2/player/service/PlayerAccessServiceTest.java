package com.ahmadisyraf39.spabs_v2.player.service;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.ahmadisyraf39.spabs_v2.membership.entity.PlayerParent;
import com.ahmadisyraf39.spabs_v2.membership.repository.PlayerParentRepository;
import com.ahmadisyraf39.spabs_v2.player.entity.Player;
import com.ahmadisyraf39.spabs_v2.security.UserPrincipal;
import com.ahmadisyraf39.spabs_v2.user.entity.Parent;
import com.ahmadisyraf39.spabs_v2.user.entity.User;
import com.ahmadisyraf39.spabs_v2.user.entity.enums.UserRole;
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