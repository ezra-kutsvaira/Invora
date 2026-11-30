package com.ezra_anotida.invoice_maker.security.authorization;

import com.ezra_anotida.invoice_maker.enums.OrganizationRole;

import java.util.EnumSet;
import org.springframework.stereotype.Component;

@Component
public class OrganizationRolePermissionResolver {

    public boolean allows(OrganizationRole role, OrganizationPermission permission){

        if(role == null || permission == null){
            return false;
        }

        return switch (role) {
            case OWNER, ADMIN -> true;

            case ACCOUNTANT -> EnumSet.of(
                    OrganizationPermission.INVOICE_READ,
                    OrganizationPermission.INVOICE_CREATE,
                    OrganizationPermission.INVOICE_UPDATE,
                    OrganizationPermission.INVOICE_ISSUE,
                    OrganizationPermission.INVOICE_CANCEL
            ).contains(permission);

            case SALES -> EnumSet.of(
                    OrganizationPermission.INVOICE_READ,
                    OrganizationPermission.INVOICE_CREATE,
                    OrganizationPermission.INVOICE_UPDATE,
                    OrganizationPermission.INVOICE_ISSUE
            ).contains(permission);

            case VIEWER ->
                    permission == OrganizationPermission.INVOICE_READ;
        };
    }
}
