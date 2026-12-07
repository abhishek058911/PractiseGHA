package com.example.loginapp.config;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Redirects back to the login page with a reason code and the typed username,
 * so the page can show a specific error message and keep the username filled in.
 */
public class LoginFailureHandler extends SimpleUrlAuthenticationFailureHandler {

    @Override
    public void onAuthenticationFailure(HttpServletRequest request,
                                        HttpServletResponse response,
                                        AuthenticationException exception)
            throws IOException, ServletException {

        String reason;
        if (exception instanceof LockedException) {
            reason = "locked";
        } else if (exception instanceof DisabledException) {
            reason = "disabled";
        } else {
            reason = "true"; // bad credentials (don't reveal whether the username exists)
        }

        String username = request.getParameter("username");
        String encoded = username == null ? "" : URLEncoder.encode(username, StandardCharsets.UTF_8);

        setDefaultFailureUrl("/login?error=" + reason + "&username=" + encoded);
        super.onAuthenticationFailure(request, response, exception);
    }
}
