
package com.shailesh.authservice.service;

import com.shailesh.authservice.dto.RegistrationRequest;
import com.shailesh.authservice.dto.RegistrationResponse;
import com.shailesh.authservice.entity.AppUser;
import com.shailesh.authservice.entity.Role;
import com.shailesh.authservice.exception.EmailAlreadyExistsException;
import com.shailesh.authservice.exception.UsernameAlreadyExistsException;
import com.shailesh.authservice.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public RegistrationResponse registerUser(RegistrationRequest request) {

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new UsernameAlreadyExistsException("Username is already registered");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new EmailAlreadyExistsException("Email is already registered");
        }

        AppUser user = new AppUser();

        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.USER);

        AppUser savedUser = userRepository.save(user);

        return new RegistrationResponse(
                "User registered successfully",
                savedUser.getUsername(),
                savedUser.getEmail()
        );
    }
}
