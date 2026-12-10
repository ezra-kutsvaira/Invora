package com.ezra_anotida.invoice_maker.service;

public interface AuthenticationMailService {
    void sendVerificationEmail(String email, String name, String rawToken);
    void sendPasswordResetEmail(String email, String name, String rawToken);
}
