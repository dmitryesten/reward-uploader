package org.service.reward_uploader.dto.in.entity;

import lombok.Builder;

@Builder
public record Employee (
    String id,
    String name
) {

}
