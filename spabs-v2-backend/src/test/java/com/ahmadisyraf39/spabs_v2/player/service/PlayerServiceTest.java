package com.ahmadisyraf39.spabs_v2.player.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.ahmadisyraf39.spabs_v2.common.exception.ResourceNotFoundException;
import com.ahmadisyraf39.spabs_v2.membership.entity.PlayerParent;
import com.ahmadisyraf39.spabs_v2.membership.entity.enums.ParentRelationship;
import com.ahmadisyraf39.spabs_v2.membership.repository.PlayerParentRepository;
import com.ahmadisyraf39.spabs_v2.player.dto.request.PlayerRequest;
import com.ahmadisyraf39.spabs_v2.player.dto.response.GuardianResponse;
import com.ahmadisyraf39.spabs_v2.player.dto.response.PlayerResponse;
import com.ahmadisyraf39.spabs_v2.player.entity.Player;
import com.ahmadisyraf39.spabs_v2.player.entity.enums.Gender;
import com.ahmadisyraf39.spabs_v2.player.mapper.PlayerMapper;
import com.ahmadisyraf39.spabs_v2.player.repository.PlayerRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.ahmadisyraf39.spabs_v2.security.UserPrincipal;
import com.ahmadisyraf39.spabs_v2.user.entity.Parent;
import com.ahmadisyraf39.spabs_v2.user.entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PlayerServiceTest {

    @Mock
    private PlayerRepository playerRepository;

    @Mock
    private PlayerMapper playerMapper;

    @Mock
    private PlayerAccessService playerAccessService;

    @Mock
    private PlayerParentRepository playerParentRepository;

    @InjectMocks
    private PlayerService playerService;


    @Test
    void create_savesAndReturnsMappedResponse() {
        Player entity = new Player();
        when(playerMapper.toEntity(org.mockito.ArgumentMatchers.any())).thenReturn(entity);
        when(playerRepository.save(entity)).thenReturn(entity);
        when(playerMapper.toResponse(entity)).thenReturn(PlayerResponse.builder().build());

        PlayerRequest request = PlayerRequest.builder()
                .fullName("Ali Hassan")
                .dateOfBirth(LocalDate.of(2014, 3, 12))
                .gender(Gender.MALE)
                .build();

        assertThat(playerService.create(request)).isNotNull();
    }

    @Test
    void getById_notFound_throwsResourceNotFoundException() {
        when(playerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> playerService.getById(1L, mock(UserPrincipal.class)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void delete_notFound_throwsResourceNotFoundException() {
        when(playerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> playerService.delete(1L)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void getGuardians_withPersonalContactAccess_includesEmailAndPhone() {
        givenPlayerWithOneGuardian();
        UserPrincipal caller = mock(UserPrincipal.class);
        when(playerAccessService.canViewPersonalContacts(caller, 5L)).thenReturn(true);

        GuardianResponse guardian = playerService.getGuardians(5L, caller).get(0);

        assertThat(guardian.email()).isEqualTo("aisha@example.com");
        assertThat(guardian.phoneNumber()).isEqualTo("0123456789");
    }

    @Test
    void getGuardians_withoutPersonalContactAccess_hidesEmailAndPhoneOnly() {
        givenPlayerWithOneGuardian();
        UserPrincipal caller = mock(UserPrincipal.class);
        when(playerAccessService.canViewPersonalContacts(caller, 5L)).thenReturn(false);

        GuardianResponse guardian = playerService.getGuardians(5L, caller).get(0);

        assertThat(guardian.email()).isNull();
        assertThat(guardian.phoneNumber()).isNull();
        assertThat(guardian.fullName()).isEqualTo("Aisha Rahman");
        assertThat(guardian.emergencyContact()).isEqualTo("0198765432");
        assertThat(guardian.relationship()).isEqualTo("MOTHER");
    }

    private void givenPlayerWithOneGuardian() {
        when(playerRepository.findById(5L)).thenReturn(Optional.of(Player.builder().id(5L).build()));
        User user = User.builder()
                .fullName("Aisha Rahman")
                .email("aisha@example.com")
                .phoneNumber("0123456789")
                .build();
        Parent parent = Parent.builder().id(30L).user(user).emergencyContact("0198765432").build();
        PlayerParent link = PlayerParent.builder()
                .id(40L)
                .parent(parent)
                .relationship(ParentRelationship.MOTHER)
                .build();
        when(playerParentRepository.findByPlayerId(5L)).thenReturn(List.of(link));
    }
}
