package com.periferia.userservice.application;

import com.periferia.userservice.domain.User;
import com.periferia.userservice.domain.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public UserProfileResponse getProfileByAlias(String alias) {
        User user = userRepository.findByAlias(alias)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        return new UserProfileResponse(
                user.getNames(),
                user.getSurnames(),
                user.getBirthdate().toString(),
                user.getAlias()
        );
    }

    public record UserProfileResponse(String names, String surnames, String birthdate, String alias) {}
}