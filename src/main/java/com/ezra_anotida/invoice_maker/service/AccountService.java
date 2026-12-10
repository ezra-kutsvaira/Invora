package com.ezra_anotida.invoice_maker.service;

import com.ezra_anotida.invoice_maker.dto.auth.CurrentUserResponse;
import com.ezra_anotida.invoice_maker.dto.auth.RegisterRequest;

public interface AccountService {
    void register(RegisterRequest request);
    CurrentUserResponse getCurrentUser(Long userId);
}
