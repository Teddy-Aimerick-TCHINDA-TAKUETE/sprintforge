package com.sprintforge.backend.service;

import com.sprintforge.backend.domain.entity.User;
import com.sprintforge.backend.domain.enums.Role;
import com.sprintforge.backend.dto.AuthDtos.AuthResponse;
import com.sprintforge.backend.dto.AuthDtos.LoginRequest;
import com.sprintforge.backend.dto.AuthDtos.RegisterRequest;
import com.sprintforge.backend.exception.DuplicateResourceException;
import com.sprintforge.backend.repository.UserRepository;
import com.sprintforge.backend.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Inscription et connexion. La connexion delegue la verification des
 * identifiants a {@link AuthenticationManager} (fourni par Spring Security),
 * plutot que de comparer manuellement les mots de passe : c'est la maniere
 * idiomatique de declencher {@code UserDetailsService} + {@code PasswordEncoder}.
 * <p>
 * Note de securite assumee : l'inscription attribue toujours le role
 * {@link Role#DEVELOPER} par defaut. L'elevation de privileges passe par
 * l'endpoint dedie {@code PATCH /api/users/{id}/role}, reserve aux administrateurs -
 * un utilisateur ne peut jamais s'auto-promouvoir a l'inscription.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new DuplicateResourceException(
                    "Le nom d'utilisateur '%s' est deja utilise".formatted(request.username()));
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException(
                    "L'email '%s' est deja utilise".formatted(request.email()));
        }

        User user = User.builder()
                .username(request.username())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.DEVELOPER)
                .enabled(true)
                .build();

        User saved = userRepository.save(user);
        return buildAuthResponse(saved);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password()));

        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new IllegalStateException(
                        "Utilisateur authentifie mais introuvable : " + request.username()));

        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        String token = jwtService.generateToken(user);
        return new AuthResponse(token, "Bearer", jwtService.getExpirationSeconds(), user.getUsername(), user.getRole());
    }
}
