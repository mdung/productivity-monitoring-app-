package com.productivity.monitoring.service;

import com.productivity.monitoring.dto.request.LoginRequest;
import com.productivity.monitoring.dto.request.RegisterRequest;
import com.productivity.monitoring.dto.response.AuthResponse;
import com.productivity.monitoring.model.Settings;
import com.productivity.monitoring.model.User;
import com.productivity.monitoring.repository.SettingsRepository;
import com.productivity.monitoring.repository.UserRepository;
import com.productivity.monitoring.security.JwtTokenProvider;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    
    private final UserRepository userRepository;
    private final SettingsRepository settingsRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final AuthenticationManager authenticationManager;
    
    public AuthService(UserRepository userRepository, SettingsRepository settingsRepository,
                      PasswordEncoder passwordEncoder, JwtTokenProvider tokenProvider,
                      AuthenticationManager authenticationManager) {
        this.userRepository = userRepository;
        this.settingsRepository = settingsRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
        this.authenticationManager = authenticationManager;
    }
    
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(User.Role.USER);
        user = userRepository.save(user);
        
        // Create default settings
        Settings settings = new Settings();
        settings.setUser(user);
        settingsRepository.save(settings);
        
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        
        String token = tokenProvider.generateToken(authentication);
        return new AuthResponse(token, "Bearer", user.getId(), user.getUsername(), user.getEmail());
    }
    
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );
        
        String token = tokenProvider.generateToken(authentication);
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return new AuthResponse(token, "Bearer", user.getId(), user.getUsername(), user.getEmail());
    }
}

