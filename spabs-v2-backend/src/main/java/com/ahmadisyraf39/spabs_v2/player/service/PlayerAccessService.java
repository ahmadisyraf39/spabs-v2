package com.ahmadisyraf39.spabs_v2.player.service;

import com.ahmadisyraf39.spabs_v2.membership.entity.enums.CoachTeamStatus;
import com.ahmadisyraf39.spabs_v2.membership.entity.enums.PlayerTeamStatus;
import com.ahmadisyraf39.spabs_v2.membership.repository.CoachTeamRepository;
import com.ahmadisyraf39.spabs_v2.membership.repository.PlayerParentRepository;
import com.ahmadisyraf39.spabs_v2.membership.repository.PlayerTeamRepository;
import com.ahmadisyraf39.spabs_v2.security.UserPrincipal;
import com.ahmadisyraf39.spabs_v2.user.entity.Coach;
import com.ahmadisyraf39.spabs_v2.user.entity.Parent;
import com.ahmadisyraf39.spabs_v2.user.entity.enums.UserRole;
import com.ahmadisyraf39.spabs_v2.user.repository.CoachRepository;
import com.ahmadisyraf39.spabs_v2.user.repository.ParentRepository;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

// Who may view which player's data
@Service
@RequiredArgsConstructor
public class PlayerAccessService {

    private final ParentRepository parentRepository;
    private final PlayerParentRepository playerParentRepository;
    private final CoachRepository coachRepository;
    private final CoachTeamRepository coachTeamRepository;
    private final PlayerTeamRepository playerTeamRepository;

    // Parents may only view their own children. Coaches and admins may view any player including guardians' emergency contacts
    public void assertCanView(UserPrincipal caller, Long playerId) {
        if (caller.getUser().getRole() != UserRole.PARENT) {
            return;
        }
        if (!getOwnChildIds(caller).contains(playerId)) {
            throw new AccessDeniedException("Not allowed to view this player");
        }
    }

    public boolean canViewPersonalContacts(UserPrincipal caller, Long playerId) {
        return switch (caller.getUser().getRole()) {
            case ADMIN, SUPER_ADMIN, PARENT -> true;
            case COACH -> coachesPlayer(caller, playerId);
            default -> false;
        };
    }

    public List<Long> getOwnChildIds(UserPrincipal caller) {
        Parent parent = parentRepository
                .findByUserId(caller.getId())
                .orElseThrow(() -> new AccessDeniedException("No parent profile for this account"));
        return playerParentRepository.findByParentId(parent.getId()).stream()
                .map(link -> link.getPlayer().getId())
                .toList();
    }

    private boolean coachesPlayer(UserPrincipal caller, Long playerId) {
        Coach coach = coachRepository
                .findByUserId(caller.getId())
                .orElseThrow(() -> new AccessDeniedException("No coach profile for this account"));
        Set<Long> activeTeamIds = coachTeamRepository.findByCoachId(coach.getId()).stream()
                .filter(link -> link.getStatus() == CoachTeamStatus.ACTIVE)
                .map(link -> link.getTeam().getId())
                .collect(Collectors.toSet());
        return playerTeamRepository.findByPlayerId(playerId).stream()
                .anyMatch(link -> link.getStatus() == PlayerTeamStatus.ACTIVE
                        && activeTeamIds.contains(link.getTeam().getId()));
    }
}