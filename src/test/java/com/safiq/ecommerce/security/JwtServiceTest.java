package com.safiq.ecommerce.security;

import static org.assertj.core.api.Assertions.assertThat;

import com.safiq.ecommerce.config.JwtProperties;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

class JwtServiceTest {

  private static final String TEST_SECRET =
      "dGVzdC1qd3Qtc2VjcmV0LWtleS1mb3ItZWNvbW1lcmNlLWFwaS0yNTYtYml0cw==";

  @Test
  void generatesAndValidatesJwtToken() {
    JwtService jwtService = new JwtService(new JwtProperties(TEST_SECRET, 60_000));
    UserDetails user =
        new User(
            "alice@example.com", "hashed", List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER")));

    String token = jwtService.generateToken(user, "CUSTOMER");

    assertThat(jwtService.extractUsername(token)).isEqualTo("alice@example.com");
    assertThat(jwtService.isTokenValid(token, user)).isTrue();
  }

  @Test
  void rejectsTokenForDifferentUser() {
    JwtService jwtService = new JwtService(new JwtProperties(TEST_SECRET, 60_000));
    UserDetails alice =
        new User(
            "alice@example.com", "hashed", List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER")));
    UserDetails bob =
        new User("bob@example.com", "hashed", List.of(new SimpleGrantedAuthority("ROLE_CUSTOMER")));

    String token = jwtService.generateToken(alice, "CUSTOMER");

    assertThat(jwtService.isTokenValid(token, bob)).isFalse();
  }
}
