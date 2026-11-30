package com.ahmadisyraf39.spabs_v2.team.dto.response;

import java.time.LocalDate;

public record CoachingStaffResponse(
        Long linkId,
        Long coachId,
        String label,   // coach's name; the portal pages already display a field with that name
        String role,
        String status,
        LocalDate joinedAt,
        LocalDate leftAt) {}