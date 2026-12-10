package com.ezra_anotida.invoice_maker.controller;

import com.ezra_anotida.invoice_maker.dto.auth.ChangePasswordRequest;
import com.ezra_anotida.invoice_maker.dto.auth.CurrentUserResponse;
import com.ezra_anotida.invoice_maker.dto.auth.ForgotPasswordRequest;
import com.ezra_anotida.invoice_maker.dto.auth.RegisterRequest;
import com.ezra_anotida.invoice_maker.dto.auth.ResendVerificationRequest;
import com.ezra_anotida.invoice_maker.dto.auth.ResetPasswordRequest;
import com.ezra_anotida.invoice_maker.dto.auth.VerifyEmailRequest;
import com.ezra_anotida.invoice_maker.security.authorization.CurrentUserService;
import com.ezra_anotida.invoice_maker.service.AccountService;
import com.ezra_anotida.invoice_maker.service.EmailVerificationService;
import com.ezra_anotida.invoice_maker.service.PasswordResetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AccountController {

    private final AccountService accountService;
    private final EmailVerificationService emailVerificationService;
    private final PasswordResetService passwordResetService;
    private final CurrentUserService currentUserService;

    public AccountController(AccountService accountService, EmailVerificationService emailVerificationService, PasswordResetService passwordResetService, CurrentUserService currentUserService) {
        this.accountService = accountService;
        this.emailVerificationService = emailVerificationService;
        this.passwordResetService = passwordResetService;
        this.currentUserService = currentUserService;
    }

    @PostMapping("/register")
    public ResponseEntity<Void> register(@Valid @RequestBody RegisterRequest request) {
        accountService.register(request);
        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }

    @PostMapping("/verify-email")
    public ResponseEntity<Void> verifyEmail(@Valid @RequestBody VerifyEmailRequest request) {
        emailVerificationService.verify(request.token());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<Void> resendVerification(
            @Valid @RequestBody ResendVerificationRequest request
    ) {
        emailVerificationService.resend(request.email());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        passwordResetService.requestReset(request.email());
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        passwordResetService.resetPassword(request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<CurrentUserResponse> currentUser() {
        return ResponseEntity.ok(accountService.getCurrentUser(currentUserService.requireUserId()));
    }

    @PostMapping("/change-password")
    public ResponseEntity<Void> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        passwordResetService.changePassword(currentUserService.requireUserId(), request);
        return ResponseEntity.noContent().build();
    }
}
