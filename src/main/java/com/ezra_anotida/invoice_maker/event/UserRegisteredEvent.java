package com.ezra_anotida.invoice_maker.event;

public record UserRegisteredEvent(String email, String name, String rawToken) { }
