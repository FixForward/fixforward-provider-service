package com.fixforward.provider.dto;

import java.util.UUID;

/** Minimal contact data exposed only to authorized internal notification clients. */
public record NotificationContactResponse(
        UUID recipientId,
        UUID providerId,
        String email
) { }
