 
package com.smartfarm.irrigation.service;

import com.smartfarm.irrigation.config.BadRequestException;
import com.smartfarm.irrigation.config.ConflictException;
import com.smartfarm.irrigation.config.ResourceNotFoundException;
import com.smartfarm.irrigation.model.User;
import com.smartfarm.irrigation.model.dto.ForgotPasswordRequest;
import com.smartfarm.irrigation.model.dto.RegisterRequest;
import com.smartfarm.irrigation.model.dto.UserResponse;
import com.smartfarm.irrigation.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {

        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new BadRequestException(
                    "Password and confirm password do not match."
            );
        }

        String email = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmail(email)) {
            throw new ConflictException(
                    "An account with this email already exists."
            );
        }

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        User savedUser = userRepository.save(user);

        return toUserResponse(savedUser);
    }

    @Transactional
    public void resetPassword(ForgotPasswordRequest request) {

        if (!request.getNewPassword().equals(
                request.getConfirmNewPassword())) {
            throw new BadRequestException(
                    "New password and confirm password do not match."
            );
        }

        String email = request.getEmail().trim().toLowerCase();

        User user = userRepository.findByUsernameOrEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "No account found with this email."
                        ));

        String encodedPassword =
                passwordEncoder.encode(request.getNewPassword());

        userRepository.updatePassword(
                user.getUserId(), encodedPassword
        );
    }

    public UserResponse getProfile(Integer userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User account not found."
                        ));

        return toUserResponse(user);
    }

    private UserResponse toUserResponse(User user) {

        return new UserResponse(
                user.getUserId(),
                user.getFullName(),
                user.getEmail(),
                user.getCreatedAt()
        );
    }
}
