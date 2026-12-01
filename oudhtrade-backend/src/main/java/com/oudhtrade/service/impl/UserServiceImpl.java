package com.oudhtrade.service.impl;

import com.oudhtrade.dto.request.LoginRequest;
import com.oudhtrade.dto.request.RegisterRequest;
import com.oudhtrade.dto.response.LoginResponse;
import com.oudhtrade.dto.response.UserResponse;
import com.oudhtrade.entity.User;
import com.oudhtrade.enums.UserRole;
import com.oudhtrade.exception.DuplicateResourceException;
import com.oudhtrade.exception.ResourceNotFoundException;
import com.oudhtrade.repository.UserRepository;
import com.oudhtrade.security.CustomUserDetails;
import com.oudhtrade.security.JwtService;
import com.oudhtrade.security.TokenRevocationService;
import com.oudhtrade.service.UserService;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl implements UserService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TokenRevocationService tokenRevocationService;

    public UserServiceImpl(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            TokenRevocationService tokenRevocationService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.tokenRevocationService = tokenRevocationService;
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email().trim(), request.password()));
        CustomUserDetails principal = (CustomUserDetails) authentication.getPrincipal();
        String token = jwtService.generateToken(principal);
        return new LoginResponse(token, "Bearer", jwtService.getExpirationMs(), toUserResponse(principal.getUser()));
    }

    @Override
    @Transactional
    public LoginResponse register(RegisterRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("An administrator account with email " + email + " already exists.");
        }

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(UserRole.VIEWER);
        user.setDisplayRole("Viewer");
        user.setActive(true);
        user = userRepository.save(user);

        CustomUserDetails details = new CustomUserDetails(user);
        String token = jwtService.generateToken(details);
        return new LoginResponse(token, "Bearer", jwtService.getExpirationMs(), toUserResponse(user));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getCurrentProfile() {
        return toUserResponse(getCurrentAuthenticatedUser());
    }

    @Override
    public void logout(String bearerToken) {
        if (bearerToken != null && !bearerToken.isBlank() && jwtService.validateToken(bearerToken)) {
            Instant expiry = jwtService.extractExpiration(bearerToken);
            tokenRevocationService.revokeToken(bearerToken, expiry);
        }
        SecurityContextHolder.clearContext();
    }

    @Override
    @Transactional(readOnly = true)
    public User getCurrentAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof CustomUserDetails details)) {
            throw new ResourceNotFoundException("Authenticated session not found.");
        }
        return userRepository.findById(details.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User account no longer exists."));
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> listUsers() {
        return userRepository.findAll().stream()
                .map(this::toUserResponse)
                .toList();
    }

    @Override
    public UserResponse toUserResponse(User user) {
        boolean canEdit = user.getRole() == UserRole.ADMIN
                || user.getRole() == UserRole.APPROVER
                || user.getRole() == UserRole.SUPER_ADMIN;
        boolean canApprove = user.getRole() == UserRole.APPROVER
                || user.getRole() == UserRole.SUPER_ADMIN;

        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getDisplayRole(),
                computeInitials(user.getFullName()),
                canEdit,
                canApprove);
    }

    private String computeInitials(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            return "AD";
        }
        String initials = Arrays.stream(fullName.trim().split("\\s+"))
                .filter(part -> !part.isEmpty())
                .limit(2)
                .map(part -> part.substring(0, 1).toUpperCase())
                .collect(Collectors.joining());
        return initials.isEmpty() ? "AD" : initials;
    }
}
