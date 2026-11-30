package com.ahmadisyraf39.spabs_v2.player.service;

import com.ahmadisyraf39.spabs_v2.membership.repository.PlayerParentRepository;
import com.ahmadisyraf39.spabs_v2.security.UserPrincipal;
import com.ahmadisyraf39.spabs_v2.user.entity.Parent;
import com.ahmadisyraf39.spabs_v2.user.entity.enums.UserRole;
import com.ahmadisyraf39.spabs_v2.user.repository.ParentRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PlayerAccessService {

    private final ParentRepository parentRepository;
    private final PlayerParentRepository playerParentRepository;

    // Parents may only view their own children. Other roles aren't restricted here;
    public void assertCanView(UserPrincipal caller, Long playerId) {
        if (caller.getUser().getRole() != UserRole.PARENT) {
            return;
        }
        if (!getOwnChildIds(caller).contains(playerId)) {
            throw new AccessDeniedException("Not allowed to view this player");
        }
    }

    public List<Long> getOwnChildIds(UserPrincipal caller) {
        Parent parent = parentRepository
                .findByUserId(caller.getId())
                .orElseThrow(() -> new AccessDeniedException("No parent profile for this account"));
        return playerParentRepository.findByParentId(parent.getId()).stream()
                .map(link -> link.getPlayer().getId())
                .toList();
    }
}