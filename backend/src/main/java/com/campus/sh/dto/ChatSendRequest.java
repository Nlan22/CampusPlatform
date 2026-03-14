package com.campus.sh.dto;

import com.campus.sh.enums.MessageType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ChatSendRequest {
    @NotNull
    private Long sessionId;
    @NotNull
    private MessageType contentType;
    @NotBlank
    private String content;
    private Long itemIdRef;
}
