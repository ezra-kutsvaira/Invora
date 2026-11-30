package com.ezra_anotida.invoice_maker.service;
import com.ezra_anotida.invoice_maker.security.authorization.OrganizationPermission;
import org.springframework.security.core.Authentication;

public interface OrganizationAuthorizationService {

    void requirePermission(Long organizationId, OrganizationPermission permission);

    boolean hasPermission(Authentication authentication, Long organizationId, OrganizationPermission permission);
}
