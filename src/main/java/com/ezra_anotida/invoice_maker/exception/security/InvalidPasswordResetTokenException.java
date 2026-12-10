package com.ezra_anotida.invoice_maker.exception.security;

import com.ezra_anotida.invoice_maker.exception.InvalidRequestException;

public class InvalidPasswordResetTokenException extends InvalidRequestException {
    public InvalidPasswordResetTokenException() {
        super("Password reset token is invalid or expired");
    }
}
