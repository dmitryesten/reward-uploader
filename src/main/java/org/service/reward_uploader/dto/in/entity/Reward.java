package org.service.reward_uploader.dto.in.entity;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record Reward (
    String id,
    String name,
    Integer employeeId,
    LocalDateTime receivedDate
) {
}
