package com.ezra_anotida.invoice_maker.service;

import com.ezra_anotida.invoice_maker.entity.User;

public interface EmailVerificationService {
    void issueForUser(User user);
    void verify(String rawToken);
    void resend(String email);
}
