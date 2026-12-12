package com.university.houserental.config;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.access.intercept.AuthorizationFilter;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;
import java.util.stream.Collectors;
import com.university.houserental.security.AccountPrincipal;
import com.university.houserental.security.LoginRateLimiter;
import com.university.houserental.security.LoginAudit;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.authentication.LoginUrlAuthenticationEntryPoint;
import org.springframework.security.web.util.matcher.RequestMatcher;
import java.time.Clock;
import java.time.Duration;

@Configuration
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    LoginRateLimiter loginRateLimiter() {
        return new LoginRateLimiter(Clock.systemUTC(), 10, Duration.ofMinutes(10), 10_000);
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, UserDetailsService users,
                                            LoginRateLimiter loginLimiter) throws Exception {
        RequestMatcher apiRequest = request -> request.getRequestURI().startsWith(request.getContextPath() + "/api/");
        OncePerRequestFilter limitLogin = new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                            FilterChain chain) throws ServletException, IOException {
                if ("POST".equals(request.getMethod())
                        && (request.getContextPath() + "/login").equals(request.getRequestURI())) {
                    long retry = loginLimiter.retryAfterSeconds(request.getRemoteAddr());
                    if (retry > 0) {
                        response.setStatus(429);
                        response.setHeader("Retry-After", Long.toString(retry));
                        response.setContentType("text/plain;charset=UTF-8");
                        response.getWriter().write("Quá nhiều lần đăng nhập. Vui lòng thử lại sau.");
                        return;
                    }
                }
                chain.doFilter(request, response);
            }
        };
        OncePerRequestFilter refreshAccess = new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                            FilterChain chain) throws ServletException, IOException {
                Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
                if (authentication != null && authentication.isAuthenticated()
                        && !(authentication instanceof AnonymousAuthenticationToken)) {
                    boolean valid;
                    try {
                        UserDetails current = users.loadUserByUsername(authentication.getName());
                        var currentRoles = current.getAuthorities().stream()
                                .map(authority -> authority.getAuthority())
                                .filter(authority -> authority.startsWith("ROLE_"))
                                .collect(Collectors.toSet());
                        var sessionRoles = authentication.getAuthorities().stream()
                                .map(authority -> authority.getAuthority())
                                .filter(authority -> authority.startsWith("ROLE_"))
                                .collect(Collectors.toSet());
                        valid = current.isEnabled() && currentRoles.equals(sessionRoles);
                        if (valid && current instanceof AccountPrincipal live
                                && authentication.getPrincipal() instanceof AccountPrincipal session) {
                            valid = live.getSecurityVersion() == session.getSecurityVersion();
                        }
                    } catch (UsernameNotFoundException ex) {
                        valid = false;
                    }
                    if (!valid) {
                        SecurityContextHolder.clearContext();
                        if (request.getSession(false) != null) request.getSession(false).invalidate();
                        response.sendRedirect(request.getContextPath() + "/login?changed");
                        return;
                    }
                }
                chain.doFilter(request, response);
            }
        };
        var loginSuccess = new SavedRequestAwareAuthenticationSuccessHandler();
        var loginFailure = new SimpleUrlAuthenticationFailureHandler("/login?error");
        return http.authorizeHttpRequests(rules -> rules
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers("/register", "/login").permitAll()
                .requestMatchers("/admin", "/admin/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/v1/csrf").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/v1/register").permitAll()
                .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/v1/favorites/**", "/api/v1/favorites").hasRole("TENANT")
                .requestMatchers(HttpMethod.POST, "/api/v1/viewings").hasRole("TENANT")
                .requestMatchers("/api/v1/viewings/mine", "/api/v1/viewings/*/cancel", "/api/v1/viewings/*/edit").hasRole("TENANT")
                .requestMatchers("/api/v1/viewings/received", "/api/v1/viewings/*/respond").hasRole("LANDLORD")
                .requestMatchers("/api/v1/my-listings/**", "/api/v1/my-listings").hasRole("LANDLORD")
                .requestMatchers(HttpMethod.GET, "/api/v1/listings/*/reviews").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/listings/*/photos", "/api/v1/listing-cards").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/v1/listings/*/reviews", "/api/v1/listings/*/reviews/**").hasRole("TENANT")
                .requestMatchers(HttpMethod.PUT, "/api/v1/listings/*/reviews/**").hasRole("TENANT")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/listings/*/reviews/**").hasRole("TENANT")
                .requestMatchers("/favorites", "/favorites/**").hasRole("TENANT")
                .requestMatchers(HttpMethod.POST, "/listings/*/reviews").hasRole("TENANT")
                .requestMatchers(HttpMethod.POST, "/listings/*/reviews/**").hasRole("TENANT")
                .requestMatchers(HttpMethod.GET, "/listings/*/reviews").permitAll()
                .requestMatchers("/viewings/new", "/viewings/mine").hasRole("TENANT")
                .requestMatchers(HttpMethod.POST, "/viewings").hasRole("TENANT")
                .requestMatchers(HttpMethod.POST, "/viewings/*/cancel").hasRole("TENANT")
                .requestMatchers("/viewings/*/edit").hasRole("TENANT")
                .requestMatchers("/viewings/received", "/viewings/*/response").hasRole("LANDLORD")
                .requestMatchers(HttpMethod.GET, "/listings/new").hasRole("LANDLORD")
                .requestMatchers("/listings/*/photos", "/listings/*/photos/**").hasRole("LANDLORD")
                .requestMatchers("/listings/mine", "/listings/export", "/listings/*/edit", "/listings/*/archive").hasRole("LANDLORD")
                .requestMatchers(HttpMethod.POST, "/listings").hasRole("LANDLORD")
                .requestMatchers(HttpMethod.GET, "/listings", "/listings/*").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/listings", "/api/v1/listings/*", "/api/v1/amenities").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/v1/listings").hasRole("LANDLORD")
                .requestMatchers(HttpMethod.PUT, "/api/v1/listings/*").hasRole("LANDLORD")
                .requestMatchers(HttpMethod.DELETE, "/api/v1/listings/*").hasRole("LANDLORD")
                .requestMatchers(HttpMethod.GET, "/photos/*").permitAll()
                .requestMatchers(HttpMethod.GET, "/", "/css/**", "/js/**", "/images/**").permitAll()
                .anyRequest().authenticated())
            .exceptionHandling(exceptions -> exceptions
                    .defaultAuthenticationEntryPointFor((request, response, exception) ->
                            apiSecurityError(response, 401, "Authentication required"), apiRequest)
                    .defaultAuthenticationEntryPointFor(new LoginUrlAuthenticationEntryPoint("/login"),
                            request -> !apiRequest.matches(request))
                    .defaultAccessDeniedHandlerFor((request, response, exception) ->
                            apiSecurityError(response, 403, "Access denied or invalid CSRF token"), apiRequest))
            .formLogin(login -> login.loginPage("/login")
                    .successHandler((request, response, authentication) -> {
                        LoginAudit.record(authentication.getName(), true);
                        if ("XMLHttpRequest".equals(request.getHeader("X-Requested-With"))) response.setStatus(204);
                        else loginSuccess.onAuthenticationSuccess(request, response, authentication);
                    })
                    .failureHandler((request, response, exception) -> {
                        LoginAudit.record(request.getParameter("username"), false);
                        if ("XMLHttpRequest".equals(request.getHeader("X-Requested-With"))) response.setStatus(401);
                        else loginFailure.onAuthenticationFailure(request, response, exception);
                    }).permitAll())
            .logout(logout -> logout.logoutSuccessHandler((request, response, authentication) -> {
                if ("XMLHttpRequest".equals(request.getHeader("X-Requested-With"))) response.setStatus(204);
                else response.sendRedirect(request.getContextPath() + "/");
            }))
            .headers(headers -> headers.contentSecurityPolicy(csp -> csp.policyDirectives(
                      "default-src 'self'; connect-src 'self' https://photon.komoot.io https://provinces.open-api.vn; img-src 'self' blob:; base-uri 'self'; form-action 'self'; object-src 'none'; frame-ancestors 'none'")))
            .addFilterBefore(limitLogin, UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(refreshAccess, AuthorizationFilter.class)
            .build();
    }

    private static void apiSecurityError(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"status\":" + status + ",\"message\":\"" + message
                + "\",\"timestamp\":\"" + java.time.OffsetDateTime.now() + "\",\"fieldErrors\":{}}");
    }
}
