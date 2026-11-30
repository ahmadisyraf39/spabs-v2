package com.ahmadisyraf39.spabs_v2.player.dto.response;

public record GuardianResponse(
        Long linkId,
        Long parentId,
        String fullName,
        String email,
        String phoneNumber,
        String emergencyContact,
        String relationship) {}