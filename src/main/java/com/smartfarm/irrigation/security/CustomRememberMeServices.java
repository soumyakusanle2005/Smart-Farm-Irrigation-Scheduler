package com.smartfarm.irrigation.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.rememberme.TokenBasedRememberMeServices;

/**
 * Extends TokenBasedRememberMeServices to allow issuing remember-me cookies
 * directly from REST JSON login endpoints.
 */
public class CustomRememberMeServices extends TokenBasedRememberMeServices {

    public CustomRememberMeServices(String key, UserDetailsService userDetailsService) {
        super(key, userDetailsService);
        setTokenValiditySeconds(14 * 24 * 60 * 60); // 14 days
    }

    public void issueRememberMeCookie(HttpServletRequest request,
                                      HttpServletResponse response,
                                      Authentication authentication) {
        onLoginSuccess(request, response, authentication);
    }
}
