package com.routineguard.service;

import com.routineguard.dto.TrustedContactDto;
import com.routineguard.dto.UserRegistrationDto;
import com.routineguard.entity.TrustedContact;
import com.routineguard.entity.User;
import com.routineguard.repository.TrustedContactRepository;
import com.routineguard.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final TrustedContactRepository trustedContactRepository;

    public UserService(UserRepository userRepository, TrustedContactRepository trustedContactRepository) {
        this.userRepository = userRepository;
        this.trustedContactRepository = trustedContactRepository;
    }

    public User getUserById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public User updateProfile(Long userId, UserRegistrationDto dto) {
        User user = getUserById(userId);
        user.setFullName(dto.getFullName());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setHomeAddress(dto.getHomeAddress());
        if (dto.getPassword() != null && !dto.getPassword().isBlank()) {
            user.setPassword(dto.getPassword());
        }
        return userRepository.save(user);
    }

    public TrustedContact addTrustedContact(TrustedContactDto dto) {
        User user = getUserById(dto.getUserId());
        TrustedContact contact = new TrustedContact();
        contact.setUser(user);
        contact.setName(dto.getName());
        contact.setRelation(dto.getRelation());
        contact.setPhone(dto.getPhone());
        contact.setEmail(dto.getEmail());
        return trustedContactRepository.save(contact);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public List<TrustedContact> getTrustedContacts(Long userId) {
        return trustedContactRepository.findByUserId(userId);
    }
}
