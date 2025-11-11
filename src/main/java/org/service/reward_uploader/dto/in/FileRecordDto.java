package org.service.reward_uploader.dto.in;

import lombok.Builder;

import java.time.LocalDateTime;


@Builder
public record FileRecordDto (

    String id,
    String name,
    String idReward,
    String nameReward,
    LocalDateTime createdTime

) {
}
