package com.ezra_anotida.invoice_maker.security.authorization;

import com.ezra_anotida.invoice_maker.security.authentication.InvoraUserDetails;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    public Long requireUserId(){

        return requireUserId(SecurityContextHolder.getContext().getAuthentication());

    }

    public Long requireUserId(Authentication authentication){

        if(authentication == null || !authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken){
            throw new AuthenticationCredentialsNotFoundException("Authentication is required");
        }

        Object principal = authentication.getPrincipal();

        if(principal instanceof InvoraUserDetails userDetails){
            return userDetails.getUserId();
        }

        if(principal instanceof Jwt jwt){
            try{
                return Long.valueOf(jwt.getSubject());
            } catch (NumberFormatException exception){
                throw new AuthenticationCredentialsNotFoundException("Invalid user identifier in access token", exception);
            }
        }

        throw new AuthenticationCredentialsNotFoundException("Unsupported authenticated principal");
    }
}
