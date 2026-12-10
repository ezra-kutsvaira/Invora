package com.ezra_anotida.invoice_maker.event;

public record PasswordResetRequestedEvent(String email, String name, String rawToken) { }
