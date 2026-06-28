package com.auntyshop.config;

import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);

    @Value("${app.admin.username}")
    private String adminUsername;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.GET, "/api/products/**").permitAll()
                .requestMatchers("/", "/index.html", "/login.html", "/unauthorized.html", "/error", "/order.html").permitAll()
                .requestMatchers("/uploads/**").permitAll()
                .requestMatchers("/h2-console/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/order/notify").permitAll()
                .requestMatchers(HttpMethod.POST,   "/api/products/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT,    "/api/products/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/products/**").hasRole("ADMIN")
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login.html")
                .loginProcessingUrl("/perform_login")
                .defaultSuccessUrl("/?admin=true", true)
                .failureUrl("/login.html?error=true")
                .successHandler((request, response, authentication) -> {
                    log.info("Login successful - user='{}', ip={}",
                            authentication.getName(), request.getRemoteAddr());
                    response.sendRedirect("/?admin=true");
                })
                .failureHandler((request, response, exception) -> {
                    log.warn("Login failed - ip={}, reason={}",
                            request.getRemoteAddr(), exception.getMessage());
                    response.sendRedirect("/login.html?error=true");
                })
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/perform_logout")
                .logoutSuccessUrl("/")
                .addLogoutHandler((request, response, authentication) -> {
                    if (authentication != null) {
                        log.info("User logged out - user='{}'", authentication.getName());
                    }
                })
                .permitAll()
            )
            .exceptionHandling(ex -> ex
                // Unauthenticated: API calls get 401, browser requests go to login
                .authenticationEntryPoint((request, response, authException) -> {
                    String path = request.getRequestURI();
                    log.warn("Unauthenticated access attempt - path='{}', ip={}",
                            path, request.getRemoteAddr());
                    if (path.startsWith("/api/")) {
                        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");
                    } else {
                        response.sendRedirect("/login.html");
                    }
                })
                // Authenticated but wrong role: go to unauthorized page
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    String path = request.getRequestURI();
                    String user = request.getUserPrincipal() != null
                            ? request.getUserPrincipal().getName() : "anonymous";
                    log.warn("Access denied - user='{}', path='{}', ip={}",
                            user, path, request.getRemoteAddr());
                    if (path.startsWith("/api/")) {
                        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access Denied");
                    } else {
                        response.sendRedirect("/unauthorized.html");
                    }
                })
            )
            .headers(headers -> headers
                .frameOptions(frame -> frame.disable())
            );

        return http.build();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        log.info("Initializing admin user: '{}'", adminUsername);
        var admin = User.builder()
                .username(adminUsername)
                .password(passwordEncoder().encode(adminPassword))
                .roles("ADMIN")
                .build();
        return new InMemoryUserDetailsManager(admin);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
