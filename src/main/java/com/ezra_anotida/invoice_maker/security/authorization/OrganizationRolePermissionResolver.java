package com.ezra_anotida.invoice_maker.security.authorization;

import com.ezra_anotida.invoice_maker.enums.OrganizationRole;

import java.util.EnumSet;
import java.util.Set;

import org.springframework.stereotype.Component;

@Component
public class OrganizationRolePermissionResolver {

    private static final Set<OrganizationPermission> OWNER_ADMIN = EnumSet.allOf(OrganizationPermission.class);

    private static final Set<OrganizationPermission> ACCOUNTANT =
            EnumSet.of(
                    OrganizationPermission.ORGANIZATION_READ,
                    OrganizationPermission.MEMBERSHIP_READ,
                    OrganizationPermission.CUSTOMER_READ,
                    OrganizationPermission.PRODUCT_READ,
                    OrganizationPermission.CURRENCY_READ,
                    OrganizationPermission.COMPANY_PROFILE_READ,
                    OrganizationPermission.INVOICE_READ,
                    OrganizationPermission.INVOICE_CREATE,
                    OrganizationPermission.INVOICE_UPDATE,
                    OrganizationPermission.INVOICE_ISSUE,
                    OrganizationPermission.INVOICE_CANCEL,
                    OrganizationPermission.PAYMENT_READ,
                    OrganizationPermission.PAYMENT_RECORD,
                    OrganizationPermission.PAYMENT_UPDATE,
                    OrganizationPermission.AUDIT_READ
            );

    private static final Set<OrganizationPermission> SALES =
            EnumSet.of(
                    OrganizationPermission.ORGANIZATION_READ,
                    OrganizationPermission.CUSTOMER_READ,
                    OrganizationPermission.PRODUCT_READ,
                    OrganizationPermission.CURRENCY_READ,
                    OrganizationPermission.COMPANY_PROFILE_READ,
                    OrganizationPermission.INVOICE_READ,
                    OrganizationPermission.INVOICE_CREATE,
                    OrganizationPermission.INVOICE_UPDATE,
                    OrganizationPermission.INVOICE_ISSUE,
                    OrganizationPermission.PAYMENT_READ,
                    OrganizationPermission.PAYMENT_RECORD
            );

    private static final Set<OrganizationPermission> VIEWER =
            EnumSet.of(
                    OrganizationPermission.ORGANIZATION_READ,
                    OrganizationPermission.CUSTOMER_READ,
                    OrganizationPermission.PRODUCT_READ,
                    OrganizationPermission.CURRENCY_READ,
                    OrganizationPermission.COMPANY_PROFILE_READ,
                    OrganizationPermission.INVOICE_READ,
                    OrganizationPermission.PAYMENT_READ
            );

    public boolean allows(OrganizationRole role, OrganizationPermission permission) {
        if (role == null || permission == null) {
            return false;
        }

        return switch (role) {
            case OWNER, ADMIN -> OWNER_ADMIN.contains(permission);
            case ACCOUNTANT -> ACCOUNTANT.contains(permission);
            case SALES -> SALES.contains(permission);
            case VIEWER -> VIEWER.contains(permission);
        };
    }

}
