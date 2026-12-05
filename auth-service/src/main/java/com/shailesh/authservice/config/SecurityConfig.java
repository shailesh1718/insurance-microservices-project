
package com.shailesh.authservice.config;

import com.shailesh.authservice.security.InternalApiKeyFilter;
import com.shailesh.authservice.service.CustomUserDetailsService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
//@RequiredArgsConstructor
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;
    private final InternalApiKeyFilter internalApiKeyFilter;

    public SecurityConfig(
            CustomUserDetailsService customUserDetailsService,
            InternalApiKeyFilter internalApiKeyFilter) {

        this.customUserDetailsService = customUserDetailsService;
        this.internalApiKeyFilter = internalApiKeyFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        /*Here, you are telling Spring Security:
        1. Use DaoAuthenticationProvider for username/password authentication.
        2. Use your CustomUserDetailsService to fetch user details.
        3. Use BCryptPasswordEncoder to verify passwords.*/
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(customUserDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationProvider authenticationProvider) {
        //Spring automatically injects the AuthenticationProvider bean created by the first method.
        return authenticationProvider::authenticate;
       /* if authenticate(token) is called, flow comes here that is to authentication manager then it
        assigns to Authentication provider and passes same token*/
        /*return authenticationToken ->
                authenticationProvider.authenticate(authenticationToken);*/
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/register").permitAll()
                        .requestMatchers("/api/auth/login").permitAll()
                        .requestMatchers("/api/auth/customer-association").permitAll()
                        .requestMatchers("/api/auth/customer/**").permitAll()
                        .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
                        .anyRequest().authenticated()

                )
                .addFilterBefore(internalApiKeyFilter, UsernamePasswordAuthenticationFilter.class);
                //Execute InternalApiKeyFilter before UsernamePasswordAuthenticationFilter.


        return http.build();
    }
}
