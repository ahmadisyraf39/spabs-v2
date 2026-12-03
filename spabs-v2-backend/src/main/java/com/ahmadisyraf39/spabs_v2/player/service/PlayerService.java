package com.ahmadisyraf39.spabs_v2.player.service;

import com.ahmadisyraf39.spabs_v2.common.exception.ResourceNotFoundException;
import com.ahmadisyraf39.spabs_v2.membership.repository.PlayerParentRepository;
import com.ahmadisyraf39.spabs_v2.player.dto.request.PlayerRequest;
import com.ahmadisyraf39.spabs_v2.player.dto.response.GuardianResponse;
import com.ahmadisyraf39.spabs_v2.player.dto.response.PlayerResponse;
import com.ahmadisyraf39.spabs_v2.player.entity.Player;
import com.ahmadisyraf39.spabs_v2.player.mapper.PlayerMapper;
import com.ahmadisyraf39.spabs_v2.player.repository.PlayerRepository;
import java.util.List;

import com.ahmadisyraf39.spabs_v2.security.UserPrincipal;
import com.ahmadisyraf39.spabs_v2.user.entity.Parent;
import com.ahmadisyraf39.spabs_v2.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PlayerService {

    private final PlayerRepository playerRepository;
    private final PlayerMapper playerMapper;
    private final PlayerAccessService playerAccessService;
    private final PlayerParentRepository playerParentRepository;

    public PlayerResponse create(PlayerRequest request) {
        Player player = playerMapper.toEntity(request);
        return playerMapper.toResponse(playerRepository.save(player));
    }

    public PlayerResponse getById(Long id, UserPrincipal caller) {
        Player player = findEntityById(id);
        playerAccessService.assertCanView(caller, id);
        return playerMapper.toResponse(player);
    }

    public List<PlayerResponse> getAll() {
        return playerRepository.findAll().stream().map(playerMapper::toResponse).toList();
    }

    public List<PlayerResponse> getMine(UserPrincipal caller) {
        return playerRepository.findAllById(playerAccessService.getOwnChildIds(caller)).stream()
                .map(playerMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<GuardianResponse> getGuardians(Long playerId, UserPrincipal caller) {
        findEntityById(playerId);
        playerAccessService.assertCanView(caller, playerId);
        boolean showPersonalContacts = playerAccessService.canViewPersonalContacts(caller, playerId);
        return playerParentRepository.findByPlayerId(playerId).stream()
                .map(link -> {
                    Parent parent = link.getParent();
                    User user = parent.getUser();
                    return new GuardianResponse(
                            link.getId(),
                            parent.getId(),
                            user.getFullName(),
                            showPersonalContacts ? user.getEmail() : null,
                            showPersonalContacts ? user.getPhoneNumber() : null,
                            parent.getEmergencyContact(),
                            link.getRelationship().name());
                })
                .toList();
    }

    public PlayerResponse update(Long id, PlayerRequest request) {
        Player player = findEntityById(id);
        playerMapper.updateEntity(player, request);
        return playerMapper.toResponse(playerRepository.save(player));
    }

    public void delete(Long id) {
        playerRepository.delete(findEntityById(id));
    }

    private Player findEntityById(Long id) {
        return playerRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Player not found: " + id));
    }
}
