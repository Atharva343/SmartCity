package com.smartcity.service;

import com.smartcity.dto.*;
import com.smartcity.entity.User;
import com.smartcity.exception.ApiException;
import com.smartcity.repository.UserRepository;
import com.smartcity.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Value("${admin.invite-code}")
    private String adminInviteCode;

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^(\\+91[\\s-]?)?[6-9]\\d{9}$");

    public AuthResponse registerUser(RegisterRequest req) {
        // Required fields check
        List<String> missing = new ArrayList<>();
        if (req.getName() == null || req.getName().trim().isEmpty()) missing.add("name");
        if (req.getEmail() == null || req.getEmail().trim().isEmpty()) missing.add("email");
        if (req.getPhone() == null || req.getPhone().trim().isEmpty()) missing.add("phone");
        if (req.getPassword() == null || req.getPassword().isEmpty()) missing.add("password");

        if (!missing.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Missing required fields: " + String.join(", ", missing));
        }

        // Formats check
        if (!EMAIL_PATTERN.matcher(req.getEmail()).matches()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid email address format");
        }

        String rawPhone = req.getPhone().replaceAll("\\s", "");
        if (!PHONE_PATTERN.matcher(rawPhone).matches()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid phone number. Must be a valid 10-digit Indian mobile number (starts with 6-9)");
        }

        validatePasswordStrength(req.getPassword());

        // Duplicates check
        if (userRepository.findByEmail(req.getEmail().toLowerCase()).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "This email is already registered");
        }

        String phoneNumbersOnly = req.getPhone().replaceAll("\\D", "");
        if (userRepository.findByPhoneRegex(phoneNumbersOnly).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "This phone number is already registered");
        }

        User user = User.builder()
                .name(req.getName().trim())
                .email(req.getEmail().toLowerCase().trim())
                .phone(req.getPhone().trim())
                .password(passwordEncoder.encode(req.getPassword()))
                .role("user")
                .isActive(true)
                .build();

        userRepository.save(user);

        String token = jwtTokenProvider.generateToken(user.getId());
        return AuthResponse.builder()
                .success(true)
                .token(token)
                .user(mapToUserDto(user))
                .build();
    }

    public AuthResponse registerAdmin(RegisterAdminRequest req) {
        // Invite code validation
        if (req.getInviteCode() == null || !req.getInviteCode().equals(adminInviteCode)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Invalid or missing admin invite code");
        }

        // Required fields check
        List<String> missing = new ArrayList<>();
        if (req.getName() == null || req.getName().trim().isEmpty()) missing.add("name");
        if (req.getEmail() == null || req.getEmail().trim().isEmpty()) missing.add("email");
        if (req.getPhone() == null || req.getPhone().trim().isEmpty()) missing.add("phone");
        if (req.getPassword() == null || req.getPassword().isEmpty()) missing.add("password");
        if (req.getDepartment() == null || req.getDepartment().trim().isEmpty()) missing.add("department");

        if (!missing.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Missing required fields: " + String.join(", ", missing));
        }

        // Formats check
        if (!EMAIL_PATTERN.matcher(req.getEmail()).matches()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid email address format");
        }

        String rawPhone = req.getPhone().replaceAll("\\s", "");
        if (!PHONE_PATTERN.matcher(rawPhone).matches()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid phone number. Must be a valid 10-digit Indian mobile number (starts with 6-9)");
        }

        validatePasswordStrength(req.getPassword());

        // Duplicates check
        if (userRepository.findByEmail(req.getEmail().toLowerCase()).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "This email is already registered");
        }

        User user = User.builder()
                .name(req.getName().trim())
                .email(req.getEmail().toLowerCase().trim())
                .phone(req.getPhone().trim())
                .password(passwordEncoder.encode(req.getPassword()))
                .role("admin")
                .department(req.getDepartment().trim())
                .employeeId(req.getEmployeeId() != null ? req.getEmployeeId().trim() : null)
                .isActive(true)
                .build();

        userRepository.save(user);

        String token = jwtTokenProvider.generateToken(user.getId());
        return AuthResponse.builder()
                .success(true)
                .token(token)
                .user(mapToUserDto(user))
                .build();
    }

    public AuthResponse login(LoginRequest req) {
        if (req.getEmail() == null || req.getPassword() == null || req.getEmail().trim().isEmpty() || req.getPassword().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Email and password are required");
        }

        if (!EMAIL_PATTERN.matcher(req.getEmail()).matches()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid email format");
        }

        User user = userRepository.findByEmail(req.getEmail().toLowerCase().trim())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Incorrect email or password"));

        if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Incorrect email or password");
        }

        if (!user.isActive()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Your account has been deactivated. Contact support.");
        }

        user.setLastLogin(Instant.now());
        userRepository.save(user);

        String token = jwtTokenProvider.generateToken(user.getId());
        return AuthResponse.builder()
                .success(true)
                .token(token)
                .user(mapToUserDto(user))
                .build();
    }

    public UserDto getMe(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
        return mapToUserDto(user);
    }

    public UserDto updateProfile(String userId, ProfileRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));

        if (req.getPhone() != null) {
            String rawPhone = req.getPhone().replaceAll("\\s", "");
            if (!PHONE_PATTERN.matcher(rawPhone).matches()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid phone number format");
            }
            user.setPhone(req.getPhone().trim());
        }

        if (req.getName() != null) {
            user.setName(req.getName().trim());
        }

        userRepository.save(user);
        return mapToUserDto(user);
    }

    public void changePassword(String userId, PasswordRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));

        if (!passwordEncoder.matches(req.getCurrentPassword(), user.getPassword())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Current password is incorrect");
        }

        validatePasswordStrength(req.getNewPassword());

        user.setPassword(passwordEncoder.encode(req.getNewPassword()));
        userRepository.save(user);
    }

    private void validatePasswordStrength(String password) {
        List<String> errors = new ArrayList<>();
        if (password.length() < 8) errors.add("at least 8 characters");
        if (!Pattern.compile("[A-Z]").matcher(password).find()) errors.add("one uppercase letter");
        if (!Pattern.compile("[a-z]").matcher(password).find()) errors.add("one lowercase letter");
        if (!Pattern.compile("[0-9]").matcher(password).find()) errors.add("one number");

        if (!errors.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Password must contain: " + String.join(", ", errors));
        }
    }

    public UserDto mapToUserDto(User user) {
        if (user == null) return null;
        return UserDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .department(user.getDepartment())
                .employeeId(user.getEmployeeId())
                .isActive(user.isActive())
                .lastLogin(user.getLastLogin())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
