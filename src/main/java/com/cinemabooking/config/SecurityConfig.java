package com.cinemabooking.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.cinemabooking.repository.UserRepository;
import com.cinemabooking.security.JwtAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    private final UserRepository userRepository;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(UserRepository userRepository, JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.userRepository = userRepository;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**"))
                .cors(cors -> {
                })
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint((request, response, authException) -> {
                            if (request.getRequestURI().startsWith("/api/")) {
                                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                                response.setContentType("application/json;charset=UTF-8");
                                response.getWriter().write("{\"message\":\"Vui lòng đăng nhập\"}");
                                return;
                            }
                            response.sendRedirect("/login");
                        })
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            if (request.getRequestURI().startsWith("/api/")) {
                                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                                response.setContentType("application/json;charset=UTF-8");
                                response.getWriter().write("{\"message\":\"Bạn không có quyền thực hiện thao tác này\"}");
                                return;
                            }
                            response.sendRedirect("/error/403");
                        })
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/api/auth/**",
                                "/api/genres/**",
                                "/api/movies/**",
                                "/api/theaters/**",
                                "/api/screens/**",
                                "/api/showtimes/**",
                                "/api/seats/**",
                                "/api/news/**",
                                "/api/promotions/**",
                                "/api/festivals/**",
                                "/api/ticket_prices/**",
                                "/api/ratings/**",
                                "/api/banners/**",
                                "/",
                                "/movies/**",
                                "/movie/**",
                                "/cinemas/**",
                                "/news/**",
                                "/promotions/**",
                                "/ticket-price",
                                "/festivals",
                                "/login",
                                "/account-status",
                                "/register",
                                "/check-email",
                                "/verify-email",
                                "/verify-email/otp",
                                "/forgot-password",
                                "/reset-password",
                                "/payment/vnpay-return",
                                "/payment/failure",
                                "/booking/failure",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/assets/**",
                                "/vendor/**",
                                "/bootstrap/**",
                                "/uploads/**",
                                "/error",
                                "/api/showtimes/**"

                        ).permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers(
                                "/api/bookings/**",
                                "/api/payments/**",
                                "/api/users/profile",
                                "/api/users/*/password",
                                "/api/users/*/avatar"
                        ).authenticated()
                        .requestMatchers("/api/users/**").hasRole("ADMIN")
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/booking/**", "/payment/**", "/profile/**", "/my-bookings/**", "/user/bookings/**", "/favorites/**").authenticated()
                        .anyRequest().authenticated()
                )
                .formLogin(login -> login
                        .loginPage("/login")
                        .loginProcessingUrl("/perform-login")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .successHandler(roleAwareSuccessHandler())
                        .failureHandler((request, response, exception) -> {
                            String email = request.getParameter("email");
                            String emailParam = email == null || email.isBlank()
                                    ? ""
                                    : "&email=" + URLEncoder.encode(email.trim(), StandardCharsets.UTF_8);
                            if (hasCause(exception, LockedException.class)) {
                                response.sendRedirect("/account-status?reason=locked" + emailParam);
                            } else if (hasCause(exception, DisabledException.class)) {
                                if (email != null && !email.isBlank() && userRepository.findByEmailIgnoreCase(email).map(user -> !user.isEmailVerified()).orElse(false)) {
                                    response.sendRedirect("/account-status?reason=unverified" + emailParam);
                                } else {
                                    response.sendRedirect("/account-status?reason=disabled" + emailParam);
                                }
                            } else {
                                response.sendRedirect("/login?error");
                            }
                        })
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                )
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public AuthenticationSuccessHandler roleAwareSuccessHandler() {
        return new AuthenticationSuccessHandler() {
            @Override
            public void onAuthenticationSuccess(
                    HttpServletRequest request,
                    HttpServletResponse response,
                    org.springframework.security.core.Authentication authentication
            ) throws IOException, ServletException {
                boolean admin = authentication.getAuthorities().stream()
                        .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
                if (admin) {
                    response.sendRedirect("/admin/dashboard");
                    return;
                }
                String returnUrl = request.getParameter("returnUrl");
                response.sendRedirect(isSafeInternalReturnUrl(returnUrl) ? returnUrl : "/");
            }
        };
    }

    private boolean isSafeInternalReturnUrl(String returnUrl) {
        return returnUrl != null
                && returnUrl.startsWith("/")
                && !returnUrl.startsWith("//")
                && !returnUrl.contains("\\")
                && !returnUrl.startsWith("/login")
                && !returnUrl.startsWith("/register")
                && !returnUrl.startsWith("/admin");
    }

    private boolean hasCause(Throwable exception, Class<? extends Throwable> type) {
        Throwable current = exception;
        while (current != null) {
            if (type.isInstance(current)) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}
