package com.shailesh.authservice.service;

import com.shailesh.authservice.dto.CustomerAssociationRequest;
import com.shailesh.authservice.entity.AppUser;
import com.shailesh.authservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerAssociationService {

    private final UserRepository userRepository;

    @Transactional
    public void associateCustomer(CustomerAssociationRequest request) {

        AppUser user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (user.getCustomerId() != null) {
            throw new IllegalStateException("Customer is already associated with this user");
        }
        //Saves the change through JPA's dirty checking
        user.setCustomerId(request.getCustomerId());
    }

    @Transactional(readOnly = true)
    public Long getCustomerId(String username) {

        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (user.getCustomerId() == null) {
            throw new IllegalStateException("No customer is associated with this user");
        }

        return user.getCustomerId();
    }
}