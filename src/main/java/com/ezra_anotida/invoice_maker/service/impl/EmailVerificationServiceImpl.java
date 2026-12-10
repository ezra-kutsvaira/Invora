package com.ezra_anotida.invoice_maker.service.impl;

import com.ezra_anotida.invoice_maker.config.SecurityProperties;
import com.ezra_anotida.invoice_maker.entity.EmailVerificationToken;
import com.ezra_anotida.invoice_maker.entity.User;
import com.ezra_anotida.invoice_maker.enums.UserStatus;
import com.ezra_anotida.invoice_maker.exception.InvalidRequestException;
import com.ezra_anotida.invoice_maker.exception.security.InvalidVerificationTokenException;
import com.ezra_anotida.invoice_maker.repository.EmailVerificationTokenRepository;
import com.ezra_anotida.invoice_maker.repository.UserRepository;
import com.ezra_anotida.invoice_maker.security.token.OpaqueTokenUtils;
import com.ezra_anotida.invoice_maker.service.EmailVerificationService;
import com.ezra_anotida.invoice_maker.event.UserRegisteredEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Locale;

@Service
@Transactional
public class EmailVerificationServiceImpl implements EmailVerificationService {

    private final EmailVerificationTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final OpaqueTokenUtils tokenUtils;
    private final SecurityProperties securityProperties;
    private final ApplicationEventPublisher eventPublisher;
    private final Clock clock;

    public EmailVerificationServiceImpl(
            EmailVerificationTokenRepository tokenRepository,
            UserRepository userRepository,
            OpaqueTokenUtils tokenUtils,
            SecurityProperties securityProperties,
            ApplicationEventPublisher eventPublisher,
            Clock clock
    ) {
        this.tokenRepository = tokenRepository;
        this.userRepository = userRepository;
        this.tokenUtils = tokenUtils;
        this.securityProperties = securityProperties;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Override
    public void issueForUser(User user) {

        tokenRepository.validateUnusedTokenForUser(user.getId(), clock.instant());

        User managedUser = userRepository.findById(user.getId())
                .orElseThrow(() -> new InvalidRequestException("User account no longer exists"));

        String rawToken = tokenUtils.generateToken();

        EmailVerificationToken token = new EmailVerificationToken();

        token.setUser(managedUser);

        token.setTokenHash(tokenUtils.hashToken(rawToken));

        token.setExpiresAt(clock.instant().plus(securityProperties.emailVerificationTokenTtl()));

        tokenRepository.save(token);

        eventPublisher.publishEvent(new UserRegisteredEvent(managedUser.getEmail(), managedUser.getName(), rawToken));
    }

    @Override
    public void verify(String rawToken) {

        if (rawToken == null || rawToken.isBlank()) {
            throw new InvalidVerificationTokenException();
        }

        EmailVerificationToken token = tokenRepository
                .findByTokenHashForUpdate(tokenUtils.hashToken(rawToken))
                .orElseThrow(InvalidVerificationTokenException::new);
        Instant now = clock.instant();

        if (!token.isUsableAt(now)) {
            throw new InvalidVerificationTokenException();
        }

        token.setUsedAt(now);
        User user = token.getUser();
        user.setEmailVerifiedAt(now);
        user.setStatus(UserStatus.ACTIVE);
        userRepository.save(user);
    }

    @Override
    public void resend(String rawEmail) {
        if (rawEmail == null || rawEmail.isBlank()) return;
        userRepository.findByEmailIgnoreCase(rawEmail.trim().toLowerCase(Locale.ROOT))
                .filter(user -> user.getStatus() == UserStatus.PENDING_VERIFICATION)
                .ifPresent(this::issueForUser);
    }
}
