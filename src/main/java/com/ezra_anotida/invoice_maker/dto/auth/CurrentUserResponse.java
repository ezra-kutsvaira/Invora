package com.ezra_anotida.invoice_maker.dto.auth;

import com.ezra_anotida.invoice_maker.enums.UserStatus;
import java.time.Instant;

public record CurrentUserResponse(
        Long id,
        String name,
        String email,
        UserStatus status,
        Instant emailVerifiedAt
) { }
