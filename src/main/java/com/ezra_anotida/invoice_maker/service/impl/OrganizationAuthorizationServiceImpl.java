package com.ezra_anotida.invoice_maker.service.impl;

import com.ezra_anotida.invoice_maker.entity.OrganizationMembership;
import com.ezra_anotida.invoice_maker.enums.MembershipStatus;
import com.ezra_anotida.invoice_maker.enums.OrganizationStatus;
import com.ezra_anotida.invoice_maker.repository.OrganizationMembershipRepository;
import com.ezra_anotida.invoice_maker.repository.OrganizationRepository;
import com.ezra_anotida.invoice_maker.security.authorization.CurrentUserService;
import com.ezra_anotida.invoice_maker.security.authorization.OrganizationPermission;
import com.ezra_anotida.invoice_maker.security.authorization.OrganizationRolePermissionResolver;
import com.ezra_anotida.invoice_maker.service.OrganizationAuthorizationService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

@Service
public class OrganizationAuthorizationServiceImpl implements OrganizationAuthorizationService {

    private final CurrentUserService currentUserService;
    private final OrganizationRepository organizationRepository;
    private final OrganizationMembershipRepository membershipRepository;
    private final OrganizationRolePermissionResolver permissionResolver;

    public OrganizationAuthorizationServiceImpl(
            CurrentUserService currentUserService,
            OrganizationRepository organizationRepository,
            OrganizationMembershipRepository membershipRepository,
            OrganizationRolePermissionResolver permissionResolver) {
        this.currentUserService = currentUserService;
        this.organizationRepository = organizationRepository;
        this.membershipRepository = membershipRepository;
        this.permissionResolver = permissionResolver;
    }


    @Override
    public void requirePermission(Long organizationId, OrganizationPermission permission) {

        Long userId = currentUserService.requireUserId();

        if(!hasPermission(userId, organizationId, permission)) {
            throw new AccessDeniedException("You do not have permission to perform this action");
        }
    }

    @Override
    public boolean hasPermission(Authentication authentication, Long organizationId, OrganizationPermission permission) {
            try {
                Long userId = currentUserService.requireUserId(authentication);
                return hasPermission(userId, organizationId, permission);
            } catch (AuthenticationException exception) {
                return false;
            }
        }

    private boolean hasPermission(Long userId, Long organizationId, OrganizationPermission permission){

            if(organizationId == null || organizationId <= 0 || permission == null){
                return false;
            }

            boolean organizationExists = organizationRepository.existsById(organizationId);
            if (!organizationExists) {
                return false;
            }

            boolean organizationIsActive = organizationRepository
                    .findByIdAndStatus(organizationId, OrganizationStatus.ACTIVE)
                    .isPresent();
            // Owners/admins must retain manage access to reactivate or unsuspend
            // their workspace. All business data access requires an active org.
            if (!organizationIsActive && permission != OrganizationPermission.ORGANIZATION_MANAGE) {
                return false;
            }

            OrganizationMembership membership = membershipRepository
                    .findByOrganizationIdAndUserIdAndStatus(
                            organizationId,
                            userId,
                            MembershipStatus.ACTIVE
                    )
                    .orElse(null);

            return membership != null
                    && membership.getUser().isEnabled()
                    && permissionResolver.allows(membership.getRole(), permission);
        }
    }

