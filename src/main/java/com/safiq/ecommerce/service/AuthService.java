package com.safiq.ecommerce.service;

import com.safiq.ecommerce.domain.Role;
import com.safiq.ecommerce.domain.User;
import com.safiq.ecommerce.repository.UserRepository;
import com.safiq.ecommerce.security.JwtService;
import com.safiq.ecommerce.web.dto.AuthDtos.AuthResponse;
import com.safiq.ecommerce.web.dto.AuthDtos.LoginRequest;
import com.safiq.ecommerce.web.dto.AuthDtos.RegisterRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

  private static final Logger log = LoggerFactory.getLogger(AuthService.class);

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtService jwtService;
  private final AuthenticationManager authenticationManager;
  private final UserDetailsService userDetailsService;

  public AuthService(
      UserRepository userRepository,
      PasswordEncoder passwordEncoder,
      JwtService jwtService,
      AuthenticationManager authenticationManager,
      UserDetailsService userDetailsService) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.jwtService = jwtService;
    this.authenticationManager = authenticationManager;
    this.userDetailsService = userDetailsService;
  }

  @Transactional
  public AuthResponse register(RegisterRequest req) {
    String email = req.email().toLowerCase().trim();
    if (userRepository.existsByEmail(email)) {
      throw new BusinessRuleException("Email already registered: " + email);
    }
    Role role = req.role() != null ? req.role() : Role.CUSTOMER;
    User saved =
        userRepository.save(
            new User(email, req.fullName(), passwordEncoder.encode(req.password()), role));
    log.info("Registered user id={} role={}", saved.getId(), saved.getRole());
    UserDetails details = userDetailsService.loadUserByUsername(saved.getEmail());
    String token = jwtService.generateToken(details, saved.getRole().name());
    return new AuthResponse(token, "Bearer", saved.getId(), saved.getEmail(), saved.getRole());
  }

  public AuthResponse login(LoginRequest req) {
    String email = req.email().toLowerCase().trim();
    authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(email, req.password()));
    User user =
        userRepository
            .findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    UserDetails details = userDetailsService.loadUserByUsername(email);
    String token = jwtService.generateToken(details, user.getRole().name());
    return new AuthResponse(token, "Bearer", user.getId(), user.getEmail(), user.getRole());
  }
}
