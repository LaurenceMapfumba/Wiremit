package com.wiremit.transfers;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.util.StringUtils;

@Configuration
public class SecurityConfig {
    @BeanEndpointWhat it should do
GET /healthReturns {"status": "ok"}, and an error if the database can't be reached.
POST /transfersBody: customerId, recipientId, amount. Checks that the customer exists, the
recipient belongs to that customer, and the amount is between 10 and 1,000.
Calculates the fee and total, saves the transfer as PENDING, and returns it with
status 201. Returns 400 with a clear message for invalid input.
GET /transfers/{id}Returns one transfer, or 404 if it doesn't exist.
PATCH /transfers/{id}/cancelCancels a PENDING transfer. Returns 409 if the transfer is not PENDING.
GET /customers/{id}/transfersLists a customer's transfers, newest first. Supports an optional ?status= filter.
Write automated tests for at least two endpoints, including one test for invalid input.
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**")
                        .permitAll()
                        .requestMatchers("/health").permitAll()
                        .requestMatchers("/transfers/**", "/customers/*/transfers")
                        .hasRole("ADMIN")
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers("/api/**").hasRole("CUSTOMER")
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults())
                .build();
    }

    @Bean
    UserDetailsService userDetailsService(
            @Value("${wiremit.auth.username}") String customerUsername,
            @Value("${wiremit.auth.password}") String customerPassword,
            @Value("${wiremit.auth.admin-username}") String adminUsername,
            @Value("${wiremit.auth.admin-password}") String adminPassword,
            PasswordEncoder passwordEncoder) {
        if (!StringUtils.hasText(customerUsername) || !StringUtils.hasText(customerPassword)
                || !StringUtils.hasText(adminUsername) || !StringUtils.hasText(adminPassword)) {
            throw new IllegalArgumentException(
                    "Customer and admin API usernames and passwords must be configured");
        }
        if (customerUsername.equals(adminUsername)) {
            throw new IllegalArgumentException(
                    "Customer and admin API usernames must be different");
        }
        return new InMemoryUserDetailsManager(
                User.withUsername(customerUsername)
                        .password(passwordEncoder.encode(customerPassword))
                        .roles("CUSTOMER")
                        .build(),
                User.withUsername(adminUsername)
                        .password(passwordEncoder.encode(adminPassword))
                        .roles("ADMIN")
                        .build());
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
