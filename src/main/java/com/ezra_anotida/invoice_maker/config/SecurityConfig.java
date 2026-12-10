package com.ezra_anotida.invoice_maker.config;

import com.ezra_anotida.invoice_maker.security.authentication.InvoraUserDetailsService;
import com.ezra_anotida.invoice_maker.security.authorization.OrganizationPermission;
import com.ezra_anotida.invoice_maker.security.handler.RestAccessDeniedHandler;
import com.ezra_anotida.invoice_maker.security.handler.RestAuthenticationEntryPoint;
import com.ezra_anotida.invoice_maker.service.OrganizationAuthorizationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    /*
    Security Filter Chain
    Public and Protected Routes
    Stateless Session Management
    CORS
    CSRF Policy
    OAuth2 resource-server JWT support
    Authentication Failure Handling
    Authorization Failure Handling
    Password Encoder
    Authentication Manager
    Method Security
     */

    @Bean
    PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    AuthenticationManager authenticationManager(InvoraUserDetailsService userDetailsService, PasswordEncoder passwordEncoder){

        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return new ProviderManager(provider);
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource(@Value("${invora.security.allowed-origins:http://localhost:3000}") String allowedOrigins){

        List<String> origins = Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toList();

        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(origins);
        cors.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept", "Origin"));
        cors.setExposedHeaders(List.of("Location"));
        cors.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cors);

        return source;
    }

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtDecoder jwtDecoder,
            RestAuthenticationEntryPoint authenticationEntryPoint,
            RestAccessDeniedHandler accessDeniedHandler,
            OrganizationAuthorizationService organizationAuthorizationService
    ) throws Exception {

        http.csrf(csrf -> csrf.disable())
                .cors(cors -> {})
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .exceptionHandling(errors -> errors
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(
                                "/api/auth/login",
                                "/api/auth/refresh",
                                "/api/auth/logout"
                        ).permitAll()
                        .requestMatchers(
                                "/api/auth/register",
                                         "/api/auth/verify-email",
                                         "/api/auth/resend-verification",
                                         "/api/auth/forgot-password",
                                          "/api/auth/reset-password"
                                ).permitAll()

                        .requestMatchers("/error").permitAll()

                        //Only if OpenAPI is installed and enabled

                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**")
                        .permitAll()

                        // Organization-scoped API requests are checked against the member's role.
                        .requestMatchers("/api/organizations/{organizationId}/**")
                        .access((authentication, context) -> authorizeOrganizationRequest(
                                authentication.get(),
                                context.getVariables().get("organizationId"),
                                context.getRequest(),
                                organizationAuthorizationService
                        ))
                        .requestMatchers(
                                "/api/v1/organizations/{organizationId}",
                                "/api/v1/organizations/{organizationId}/**"
                        )
                        .access((authentication, context) -> authorizeOrganizationRequest(
                                authentication.get(),
                                context.getVariables().get("organizationId"),
                                context.getRequest(),
                                organizationAuthorizationService
                        ))

                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth -> oauth
                        .jwt(jwt -> jwt.decoder(jwtDecoder))
                        .authenticationEntryPoint(authenticationEntryPoint));

        return http.build();
    }

    private static org.springframework.security.authorization.AuthorizationDecision authorizeOrganizationRequest(
            org.springframework.security.core.Authentication authentication,
            String organizationIdValue,
            jakarta.servlet.http.HttpServletRequest request,
            OrganizationAuthorizationService authorizationService
    ) {
        Long organizationId;
        try {
            organizationId = Long.valueOf(organizationIdValue);
        } catch (RuntimeException exception) {
            // Collection and slug routes are handled by their service methods, which
            // scope their results to the authenticated user's memberships.
            return new org.springframework.security.authorization.AuthorizationDecision(true);
        }

        OrganizationPermission permission = resolvePermission(request);
        boolean allowed = permission != null
                && authorizationService.hasPermission(authentication, organizationId, permission);
        return new org.springframework.security.authorization.AuthorizationDecision(allowed);
    }

    private static OrganizationPermission resolvePermission(
            jakarta.servlet.http.HttpServletRequest request
    ) {
        String method = request.getMethod();
        String uri = request.getRequestURI();

        if (uri.matches("/api/v1/organizations/[^/]+/?")) {
            if (HttpMethod.GET.matches(method)) return OrganizationPermission.ORGANIZATION_READ;
            if (HttpMethod.PUT.matches(method) || HttpMethod.PATCH.matches(method)) {
                return OrganizationPermission.ORGANIZATION_MANAGE;
            }
            return null;
        }

        if (uri.matches("/api/v1/organizations/[^/]+/.+")) {
            return OrganizationPermission.ORGANIZATION_MANAGE;
        }

        String[] parts = uri.split("/");
        if (parts.length < 5) return null;
        String resource = parts[4];
        String action = parts.length > 5 ? parts[5] : "";

        return switch (resource) {
            case "memberships" -> HttpMethod.GET.matches(method)
                    ? OrganizationPermission.MEMBERSHIP_READ
                    : OrganizationPermission.MEMBERSHIP_MANAGE;
            case "audit-logs" -> HttpMethod.GET.matches(method)
                    ? OrganizationPermission.AUDIT_READ : null;
            case "company-profile" -> HttpMethod.GET.matches(method)
                    ? OrganizationPermission.COMPANY_PROFILE_READ
                    : OrganizationPermission.COMPANY_PROFILE_MANAGE;
            case "customers" -> HttpMethod.GET.matches(method)
                    ? OrganizationPermission.CUSTOMER_READ
                    : OrganizationPermission.CUSTOMER_MANAGE;
            case "products" -> HttpMethod.GET.matches(method)
                    ? OrganizationPermission.PRODUCT_READ
                    : OrganizationPermission.PRODUCT_MANAGE;
            case "currencies" -> HttpMethod.GET.matches(method)
                    ? OrganizationPermission.CURRENCY_READ
                    : OrganizationPermission.CURRENCY_MANAGE;
            case "invoices" -> resolveInvoicePermission(method, action, parts);
            case "payments" -> resolvePaymentPermission(method);
            default -> null;
        };
    }

    private static OrganizationPermission resolveInvoicePermission(
            String method, String action, String[] parts
    ) {
        boolean invoiceItemRoute = parts.length > 6 && "items".equals(parts[6]);
        if (invoiceItemRoute) {
            return HttpMethod.GET.matches(method)
                    ? OrganizationPermission.INVOICE_READ
                    : OrganizationPermission.INVOICE_UPDATE;
        }
        if (HttpMethod.GET.matches(method)) return OrganizationPermission.INVOICE_READ;
        if (HttpMethod.POST.matches(method)) return OrganizationPermission.INVOICE_CREATE;
        if (HttpMethod.PUT.matches(method)) return OrganizationPermission.INVOICE_UPDATE;
        if (HttpMethod.DELETE.matches(method)) return OrganizationPermission.INVOICE_DELETE;
        if (HttpMethod.PATCH.matches(method)) {
            if ("issue".equals(action)) return OrganizationPermission.INVOICE_ISSUE;
            if ("cancel".equals(action)) return OrganizationPermission.INVOICE_CANCEL;
        }
        return null;
    }

    private static OrganizationPermission resolvePaymentPermission(String method) {
        if (HttpMethod.GET.matches(method)) return OrganizationPermission.PAYMENT_READ;
        if (HttpMethod.POST.matches(method)) return OrganizationPermission.PAYMENT_RECORD;
        if (HttpMethod.PUT.matches(method)) return OrganizationPermission.PAYMENT_UPDATE;
        if (HttpMethod.PATCH.matches(method) || HttpMethod.DELETE.matches(method)) {
            return OrganizationPermission.PAYMENT_DELETE;
        }
        return null;
    }

}
