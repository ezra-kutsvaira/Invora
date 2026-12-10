package com.ezra_anotida.invoice_maker.service.impl;

import com.ezra_anotida.invoice_maker.config.SecurityProperties;
import com.ezra_anotida.invoice_maker.dto.auth.ChangePasswordRequest;
import com.ezra_anotida.invoice_maker.dto.auth.ResetPasswordRequest;
import com.ezra_anotida.invoice_maker.entity.PasswordResetToken;
import com.ezra_anotida.invoice_maker.entity.User;
import com.ezra_anotida.invoice_maker.enums.UserStatus;
import com.ezra_anotida.invoice_maker.event.PasswordResetRequestedEvent;
import com.ezra_anotida.invoice_maker.exception.InvalidRequestException;
import com.ezra_anotida.invoice_maker.exception.ResourceNotFoundException;
import com.ezra_anotida.invoice_maker.exception.security.InvalidPasswordResetTokenException;
import com.ezra_anotida.invoice_maker.repository.PasswordResetTokenRepository;
import com.ezra_anotida.invoice_maker.repository.UserRepository;
import com.ezra_anotida.invoice_maker.security.token.OpaqueTokenUtils;
import com.ezra_anotida.invoice_maker.service.PasswordResetService;
import com.ezra_anotida.invoice_maker.service.RefreshTokenService;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Locale;

@Service
@Transactional
public class PasswordResetServiceImpl implements PasswordResetService {

    private final PasswordResetTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final OpaqueTokenUtils tokenUtils;
    private final SecurityProperties securityProperties;
    private final RefreshTokenService refreshTokenService;
    private final ApplicationEventPublisher eventPublisher;
    private final Clock clock;

    public PasswordResetServiceImpl(
            PasswordResetTokenRepository tokenRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            OpaqueTokenUtils tokenUtils,
            SecurityProperties securityProperties,
            RefreshTokenService refreshTokenService,
            ApplicationEventPublisher eventPublisher,
            Clock clock
    ) {
        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenUtils = tokenUtils;
        this.securityProperties = securityProperties;
        this.refreshTokenService = refreshTokenService;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    public void requestReset(String rawEmail) {
        if (rawEmail == null || rawEmail.isBlank()) return;
        userRepository.findByEmailIgnoreCaseAndStatus(
                        rawEmail.trim().toLowerCase(Locale.ROOT), UserStatus.ACTIVE)
                .ifPresent(user -> {
                    Instant now = clock.instant();
                    tokenRepository.invalidateUnusedTokensForUser(user.getId(), now);
                    User managedUser = userRepository.findById(user.getId()).orElseThrow();
                    String rawToken = tokenUtils.generateToken();
                    PasswordResetToken token = new PasswordResetToken();
                    token.setUser(managedUser);
                    token.setTokenHash(tokenUtils.hashToken(rawToken));
                    token.setExpiresAt(now.plus(securityProperties.passwordResetTokenTtl()));
                    tokenRepository.save(token);
                    eventPublisher.publishEvent(new PasswordResetRequestedEvent(
                            managedUser.getEmail(), managedUser.getName(), rawToken));
                });
    }

    @Override
    public void resetPassword(ResetPasswordRequest request) {
        if (request == null || request.token() == null || request.token().isBlank()) {
            throw new InvalidPasswordResetTokenException();
        }
        PasswordResetToken token = tokenRepository
                .findByTokenHashForUpdate(tokenUtils.hashToken(request.token()))
                .orElseThrow(InvalidPasswordResetTokenException::new);
        Instant now = clock.instant();
        if (!token.isUsableAt(now) || token.getUser().getStatus() != UserStatus.ACTIVE) {
            throw new InvalidPasswordResetTokenException();
        }

        User user = token.getUser();
        token.setUsedAt(now);
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setPasswordChangedAt(now);
        userRepository.save(user);
        tokenRepository.invalidateUnusedTokensForUser(user.getId(), now);
        refreshTokenService.revokeAllForUser(user.getId());
    }

    @Override
    public void changePassword(Long userId, ChangePasswordRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        if (request == null || !passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new InvalidRequestException("Current password is incorrect");
        }
        if (passwordEncoder.matches(request.newPassword(), user.getPasswordHash())) {
            throw new InvalidRequestException("New password must differ from current password");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        user.setPasswordChangedAt(clock.instant());
        userRepository.save(user);
        refreshTokenService.revokeAllForUser(userId);
    }
}
