package com.resourcebooking.auth;

import com.resourcebooking.organization.Organization;
import com.resourcebooking.organization.OrganizationRepository;
import com.resourcebooking.user.User;
import com.resourcebooking.user.UserRepository;
import com.resourcebooking.user.UserResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            OrganizationRepository organizationRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalStateException("Email already registered");
        }

        Organization organization = organizationRepository.findById(request.organizationId())
                .orElseThrow(() -> new IllegalArgumentException("Organization not found"));

        User saved = userRepository.save(new User(
                request.email(),
                passwordEncoder.encode(request.password()),
                "ORG_ADMIN",
                organization
        ));

        return new UserResponse(
                saved.getId(),
                saved.getEmail(),
                saved.getRole(),
                saved.getOrganization().getId()
        );
    }

    public LoginResponse login(LoginRequest request) {
    User user = userRepository.findByEmail(request.email())
            .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

    if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
        throw new IllegalArgumentException("Invalid email or password");
    }

    return new LoginResponse(
            jwtService.createToken(user),
            "Bearer",
            jwtService.getExpirationSeconds()
    );}
}