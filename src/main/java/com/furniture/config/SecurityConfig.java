package com.furniture.config;

import java.io.IOException;
import java.time.LocalDateTime;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.furniture.security.JwtAuthenticationFilter;

import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF is disabled because this API uses stateless bearer-token authentication.
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers("/api/client-view/**").permitAll()

                        // Actuator endpoints must not be available to ordinary employees.
                        .requestMatchers("/actuator/**").hasRole("ADMIN")
                        
                        .requestMatchers("/api/auth/me").authenticated()
                        .requestMatchers("/api/employees/me").hasAnyRole("ADMIN", "EMPLOYEE")
                        .requestMatchers("/api/employee-documents/me").hasAnyRole("ADMIN", "EMPLOYEE")
                        .requestMatchers("/api/employee-documents/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/attendance-requests")
                        .hasAnyRole("ADMIN", "EMPLOYEE")
                        .requestMatchers(HttpMethod.GET, "/api/attendance-requests/employee/**")
                        .hasAnyRole("ADMIN", "EMPLOYEE")
                        .requestMatchers(HttpMethod.GET, "/api/attendances/employee/**")
                        .hasAnyRole("ADMIN", "EMPLOYEE")
                        .requestMatchers(HttpMethod.GET, "/api/tasks/my")
                        .hasAnyRole("ADMIN", "EMPLOYEE")
                        .requestMatchers(HttpMethod.PUT, "/api/tasks/*/status")
                        .hasAnyRole("ADMIN", "EMPLOYEE")
                        .requestMatchers(HttpMethod.GET, "/api/projects/my")
                        .hasAnyRole("ADMIN", "EMPLOYEE")
                        .requestMatchers("/api/work-logs/me")
                        .hasAnyRole("ADMIN", "EMPLOYEE")
                        .requestMatchers("/api/work-logs/**").hasRole("ADMIN")
                        .requestMatchers("/api/**").hasRole("ADMIN")
                        //frontend
                        .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                        .requestMatchers(
                                HttpMethod.GET,
                                "/",
                                "/login.html",
                                "/admin-dashboard.html",
                                "/clients.html",
                                "/projects.html",
                                "/sites.html",
                                "/employees.html",
                                "/employee-dashboard.html",
                                "/employee-work-logs.html",
                                "/employee-documents.html",
                                "/tasks.html",
                                "/attendance.html",
                                "/payments.html",
                                "/expenses.html",
                                "/reports.html",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/favicon.ico"
                                ).permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint((request, response, ex) ->
                                writeError(response, 401,
                                        "Login required or token invalid"))
                        .accessDeniedHandler((request, response, ex) ->
                                writeError(response, 403,
                                        "You do not have permission to do this")))
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    private static void writeError(
            HttpServletResponse response,
            int status,
            String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");
        response.getWriter().write(
                "{\"status\":" + status
                        + ",\"message\":\"" + message
                        + "\",\"timestamp\":\"" + LocalDateTime.now() + "\"}");
    }
}
