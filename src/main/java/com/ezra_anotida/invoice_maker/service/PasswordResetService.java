package com.ezra_anotida.invoice_maker.service;

import com.ezra_anotida.invoice_maker.dto.auth.ChangePasswordRequest;
import com.ezra_anotida.invoice_maker.dto.auth.ResetPasswordRequest;

public interface PasswordResetService {
    void requestReset(String email);
    void resetPassword(ResetPasswordRequest request);
    void changePassword(Long userId, ChangePasswordRequest request);
}
