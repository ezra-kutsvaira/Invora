package com.ezra_anotida.invoice_maker.exception.security;

import com.ezra_anotida.invoice_maker.exception.InvalidRequestException;

public class InvalidVerificationTokenException extends InvalidRequestException {
    public InvalidVerificationTokenException() {
        super("Verification token is invalid or expired");
    }
}
