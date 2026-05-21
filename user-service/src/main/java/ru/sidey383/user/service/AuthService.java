package ru.sidey383.user.service;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ru.sidey383.user.entity.Employer;
import ru.sidey383.user.entity.User;
import ru.sidey383.user.exception.ResourceNotFoundException;
import ru.sidey383.user.exception.UnauthorizedException;
import ru.sidey383.user.infrastructure.JwtUtil;
import ru.sidey383.user.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public String login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new UnauthorizedException("Invalid password");
        }

        String role = user instanceof Employer ? "EMPLOYER" : "JOB_SEEKER";
        return jwtUtil.generateToken(user.getId(), role);
    }
}
