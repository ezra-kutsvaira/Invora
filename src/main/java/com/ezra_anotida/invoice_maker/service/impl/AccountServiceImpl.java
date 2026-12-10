package com.ezra_anotida.invoice_maker.service.impl;

import com.ezra_anotida.invoice_maker.dto.auth.CurrentUserResponse;
import com.ezra_anotida.invoice_maker.dto.auth.RegisterRequest;
import com.ezra_anotida.invoice_maker.entity.User;
import com.ezra_anotida.invoice_maker.entity.Organization;
import com.ezra_anotida.invoice_maker.entity.OrganizationMembership;
import com.ezra_anotida.invoice_maker.enums.MembershipStatus;
import com.ezra_anotida.invoice_maker.enums.OrganizationRole;
import com.ezra_anotida.invoice_maker.enums.OrganizationStatus;
import com.ezra_anotida.invoice_maker.enums.UserStatus;
import com.ezra_anotida.invoice_maker.exception.DuplicateResourceException;
import com.ezra_anotida.invoice_maker.exception.ResourceNotFoundException;
import com.ezra_anotida.invoice_maker.repository.UserRepository;
import com.ezra_anotida.invoice_maker.repository.OrganizationRepository;
import com.ezra_anotida.invoice_maker.repository.OrganizationMembershipRepository;
import com.ezra_anotida.invoice_maker.service.AccountService;
import com.ezra_anotida.invoice_maker.service.EmailVerificationService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.text.Normalizer;

@Service
@Transactional
public class AccountServiceImpl implements AccountService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailVerificationService emailVerificationService;
    private final OrganizationRepository organizationRepository;
    private final OrganizationMembershipRepository membershipRepository;

    public AccountServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            EmailVerificationService emailVerificationService,
            OrganizationRepository organizationRepository,
            OrganizationMembershipRepository membershipRepository
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailVerificationService = emailVerificationService;
        this.organizationRepository = organizationRepository;
        this.membershipRepository = membershipRepository;
    }

    @Override
    public void register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("User", "email", email);
        }

        User user = new User();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setStatus(UserStatus.PENDING_VERIFICATION);
        user.setEmailVerifiedAt(null);
        User saved = userRepository.saveAndFlush(user);

        String organizationSlug = normalizeSlug(request.organizationSlug(), request.organizationName());
        if (organizationRepository.existsBySlugIgnoreCase(organizationSlug)) {
            throw new DuplicateResourceException("Organization", "slug", organizationSlug);
        }
        Organization organization = new Organization();
        organization.setName(request.organizationName().trim());
        organization.setSlug(organizationSlug);
        organization.setStatus(OrganizationStatus.ACTIVE);
        Organization savedOrganization = organizationRepository.save(organization);

        OrganizationMembership ownerMembership = new OrganizationMembership();
        ownerMembership.setOrganization(savedOrganization);
        ownerMembership.setUser(saved);
        ownerMembership.setRole(OrganizationRole.OWNER);
        ownerMembership.setStatus(MembershipStatus.ACTIVE);
        membershipRepository.save(ownerMembership);

        emailVerificationService.issueForUser(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public CurrentUserResponse getCurrentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        return new CurrentUserResponse(
                user.getId(), user.getName(), user.getEmail(),
                user.getStatus(), user.getEmailVerifiedAt()
        );
    }

    private String normalizeSlug(String requestedSlug, String organizationName) {
        String slug = requestedSlug == null || requestedSlug.isBlank()
                ? Normalizer.normalize(organizationName, Normalizer.Form.NFD)
                    .replaceAll("\\p{M}", "")
                    .toLowerCase(Locale.ROOT)
                    .trim()
                    .replaceAll("[^a-z0-9]+", "-")
                    .replaceAll("^-+|-+$", "")
                : requestedSlug.trim().toLowerCase(Locale.ROOT);
        if (slug.isBlank() || !slug.matches("^[a-z0-9]+(?:-[a-z0-9]+)*$")) {
            throw new com.ezra_anotida.invoice_maker.exception.InvalidRequestException(
                    "A valid organization slug could not be created");
        }
        if (slug.length() > 100) {
            slug = slug.substring(0, 100).replaceAll("-+$", "");
        }
        return slug;
    }
}
