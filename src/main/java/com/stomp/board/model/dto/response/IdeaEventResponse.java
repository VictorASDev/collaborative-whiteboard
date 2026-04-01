package com.stomp.board.model.dto.response;

import java.util.UUID;

public record IdeaEventResponse(String type, UUID id, IdeaDTO data) {
}
