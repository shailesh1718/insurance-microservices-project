
package com.shailesh.authservice.service;

import com.shailesh.authservice.dto.LoginRequest;
import com.shailesh.authservice.dto.LoginResponse;
import com.shailesh.authservice.entity.AppUser;
import com.shailesh.authservice.repository.UserRepository;
import com.shailesh.authservice.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    public LoginResponse login(LoginRequest request) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.getUsername(),
                                request.getPassword()
                        )
                );

       /*
        this is the approach we did earlier but its not required since we can fetch username directly through authentication object
        and pass it to findByUsername method.

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        AppUser appUser = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
         */

        AppUser appUser = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        String token = jwtService.generateToken(appUser);

        return new LoginResponse(
                token,
                "Bearer",
                jwtService.getExpirationInSeconds()
        );
    }
}
