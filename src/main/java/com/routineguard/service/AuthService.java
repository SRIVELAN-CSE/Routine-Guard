package com.routineguard.service;

import com.routineguard.dto.LoginDto;
import com.routineguard.dto.UserRegistrationDto;
import com.routineguard.entity.Admin;
import com.routineguard.entity.User;
import com.routineguard.repository.AdminRepository;
import com.routineguard.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final AdminRepository adminRepository;

    public AuthService(UserRepository userRepository, AdminRepository adminRepository) {
        this.userRepository = userRepository;
        this.adminRepository = adminRepository;
    }

    public User registerUser(UserRegistrationDto dto) {
        userRepository.findByEmail(dto.getEmail()).ifPresent(user -> {
            throw new IllegalArgumentException("Email already registered");
        });

        User user = new User();
        user.setFullName(dto.getFullName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setPassword(dto.getPassword());
        user.setHomeAddress(dto.getHomeAddress());
        return userRepository.save(user);
    }

    public Optional<User> authenticateUser(LoginDto loginDto) {
        Optional<User> user = userRepository.findByEmail(loginDto.getUsernameOrEmail());
        if (user.isPresent() && user.get().getPassword().equals(loginDto.getPassword())) {
            return user;
        }
        return userRepository.findByEmail(loginDto.getUsernameOrEmail())
                .filter(found -> found.getPassword().equals(loginDto.getPassword()));
    }

    public Optional<Admin> authenticateAdmin(LoginDto loginDto) {
        return adminRepository.findByUsername(loginDto.getUsernameOrEmail())
                .filter(admin -> admin.getPassword().equals(loginDto.getPassword()));
    }
}
