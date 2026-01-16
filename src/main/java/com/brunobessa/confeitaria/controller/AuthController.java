package com.brunobessa.confeitaria.controller;

import com.brunobessa.confeitaria.config.JwtTokenUtil;
import com.brunobessa.confeitaria.dto.JwtResponse;
import com.brunobessa.confeitaria.dto.LoginRequest;
import com.brunobessa.confeitaria.dto.UserRegistrationDto;
import com.brunobessa.confeitaria.entity.User;
import com.brunobessa.confeitaria.service.CustomUserDetailsService;
import com.brunobessa.confeitaria.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AuthController {

  @Autowired
  private AuthenticationManager authenticationManager;

  @Autowired
  private UserService userService;

  @Autowired
  private CustomUserDetailsService userDetailsService;

  @Autowired
  private JwtTokenUtil jwtTokenUtil;

  @PostMapping("/login")
  public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
    try {
      authenticate(loginRequest.getUsernameOrEmail(), loginRequest.getPassword());

      final UserDetails userDetails = userDetailsService.loadUserByUsername(loginRequest.getUsernameOrEmail());
      final String token = jwtTokenUtil.generateToken(userDetails);

      // Buscar dados completos do usuário
      User user = userService.findByUsername(userDetails.getUsername())
          .orElseThrow(() -> new RuntimeException("User not found"));

      JwtResponse jwtResponse = new JwtResponse(
          token,
          user.getId(),
          user.getUsername(),
          user.getEmail(),
          user.getFirstName(),
          user.getLastName(),
          user.getRole());

      return ResponseEntity.ok(jwtResponse);

    } catch (DisabledException e) {
      return ResponseEntity.badRequest().body(createErrorResponse("USER_DISABLED", "User account is disabled"));
    } catch (BadCredentialsException e) {
      return ResponseEntity.badRequest()
          .body(createErrorResponse("INVALID_CREDENTIALS", "Invalid username or password"));
    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("LOGIN_ERROR", e.getMessage()));
    }
  }

  @PostMapping("/register")
  public ResponseEntity<?> register(@Valid @RequestBody UserRegistrationDto registrationDto) {
    try {
      // Verificar se usuário já existe
      if (userService.existsByUsername(registrationDto.getUsername())) {
        return ResponseEntity.badRequest()
            .body(createErrorResponse("USERNAME_TAKEN", "Username is already taken"));
      }

      if (userService.existsByEmail(registrationDto.getEmail())) {
        return ResponseEntity.badRequest()
            .body(createErrorResponse("EMAIL_TAKEN", "Email is already in use"));
      }

      // Criar usuário (sempre como USER, não permitir criar ADMIN via registro
      // público)
      registrationDto.setRole(User.Role.USER);
      User user = userService.createUser(registrationDto);

      Map<String, Object> response = new HashMap<>();
      response.put("message", "User registered successfully");
      response.put("user", createUserResponse(user));

      return ResponseEntity.ok(response);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("REGISTRATION_ERROR", e.getMessage()));
    }
  }

  @PostMapping("/refresh")
  public ResponseEntity<?> refreshToken(@RequestHeader("Authorization") String authHeader) {
    try {
      if (authHeader != null && authHeader.startsWith("Bearer ")) {
        String token = authHeader.substring(7);
        String username = jwtTokenUtil.getUsernameFromToken(token);

        UserDetails userDetails = userDetailsService.loadUserByUsername(username);

        if (jwtTokenUtil.validateToken(token, userDetails)) {
          String newToken = jwtTokenUtil.generateToken(userDetails);

          Map<String, String> response = new HashMap<>();
          response.put("token", newToken);
          response.put("type", "Bearer");

          return ResponseEntity.ok(response);
        }
      }

      return ResponseEntity.badRequest().body(createErrorResponse("INVALID_TOKEN", "Invalid or expired token"));

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("TOKEN_REFRESH_ERROR", e.getMessage()));
    }
  }

  @GetMapping("/me")
  public ResponseEntity<?> getCurrentUser(@RequestHeader("Authorization") String authHeader) {
    try {
      if (authHeader != null && authHeader.startsWith("Bearer ")) {
        String token = authHeader.substring(7);
        String username = jwtTokenUtil.getUsernameFromToken(token);

        User user = userService.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));

        return ResponseEntity.ok(createUserResponse(user));
      }

      return ResponseEntity.badRequest().body(createErrorResponse("INVALID_TOKEN", "Invalid token"));

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("USER_INFO_ERROR", e.getMessage()));
    }
  }

  private void authenticate(String username, String password) throws Exception {
    try {
      authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
    } catch (DisabledException e) {
      throw new Exception("USER_DISABLED", e);
    } catch (BadCredentialsException e) {
      throw new Exception("INVALID_CREDENTIALS", e);
    }
  }

  private Map<String, Object> createErrorResponse(String error, String message) {
    Map<String, Object> response = new HashMap<>();
    response.put("error", error);
    response.put("message", message);
    return response;
  }

  private Map<String, Object> createUserResponse(User user) {
    Map<String, Object> userInfo = new HashMap<>();
    userInfo.put("id", user.getId());
    userInfo.put("username", user.getUsername());
    userInfo.put("email", user.getEmail());
    userInfo.put("firstName", user.getFirstName());
    userInfo.put("lastName", user.getLastName());
    userInfo.put("fullName", user.getFullName());
    userInfo.put("role", user.getRole());
    userInfo.put("enabled", user.isEnabled());
    userInfo.put("createdAt", user.getCreatedAt());
    return userInfo;
  }
}

