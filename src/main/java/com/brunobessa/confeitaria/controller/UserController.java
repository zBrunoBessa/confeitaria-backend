package com.brunobessa.confeitaria.controller;

import com.brunobessa.confeitaria.config.JwtTokenUtil;
import com.brunobessa.confeitaria.dto.UserUpdateDto;
import com.brunobessa.confeitaria.entity.User;
import com.brunobessa.confeitaria.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@PreAuthorize("hasAnyRole('USER', 'ADMIN')")
@CrossOrigin(origins = "*", maxAge = 3600)
public class UserController {

  @Autowired
  private UserService userService;

  @Autowired
  private JwtTokenUtil jwtTokenUtil;

  // Perfil do usuário logado
  @GetMapping("/profile")
  public ResponseEntity<?> getProfile(@RequestHeader("Authorization") String authHeader) {
    try {
      User user = getCurrentUser(authHeader);
      return ResponseEntity.ok(createUserResponse(user));

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("PROFILE_ERROR", e.getMessage()));
    }
  }

  @PutMapping("/profile")
  public ResponseEntity<?> updateProfile(@RequestHeader("Authorization") String authHeader,
      @Valid @RequestBody UserUpdateDto updateDto) {
    try {
      User currentUser = getCurrentUser(authHeader);
      User updatedUser = userService.updateUser(currentUser.getId(), updateDto);

      Map<String, Object> response = new HashMap<>();
      response.put("message", "Profile updated successfully");
      response.put("user", createUserResponse(updatedUser));

      return ResponseEntity.ok(response);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("PROFILE_UPDATE_ERROR", e.getMessage()));
    }
  }

  // Alteração de senha
  @PutMapping("/change-password")
  public ResponseEntity<?> changePassword(@RequestHeader("Authorization") String authHeader,
      @RequestBody Map<String, String> passwordData) {
    try {
      User currentUser = getCurrentUser(authHeader);

      String oldPassword = passwordData.get("oldPassword");
      String newPassword = passwordData.get("newPassword");

      if (oldPassword == null || newPassword == null) {
        return ResponseEntity.badRequest()
            .body(createErrorResponse("INVALID_DATA", "Old password and new password are required"));
      }

      if (newPassword.length() < 6) {
        return ResponseEntity.badRequest()
            .body(createErrorResponse("WEAK_PASSWORD", "New password must be at least 6 characters long"));
      }

      userService.changePassword(currentUser.getId(), oldPassword, newPassword);

      Map<String, String> response = new HashMap<>();
      response.put("message", "Password changed successfully");

      return ResponseEntity.ok(response);

    } catch (IllegalArgumentException e) {
      return ResponseEntity.badRequest()
          .body(createErrorResponse("INVALID_OLD_PASSWORD", "Current password is incorrect"));
    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("PASSWORD_CHANGE_ERROR", e.getMessage()));
    }
  }

  // Dashboard do usuário
  @GetMapping("/dashboard")
  public ResponseEntity<?> getUserDashboard(@RequestHeader("Authorization") String authHeader) {
    try {
      User currentUser = getCurrentUser(authHeader);

      Map<String, Object> dashboard = new HashMap<>();
      dashboard.put("user", createUserResponse(currentUser));
      dashboard.put("accountStatus", currentUser.isEnabled() ? "Active" : "Inactive");
      dashboard.put("memberSince", currentUser.getCreatedAt());
      dashboard.put("lastUpdated", currentUser.getUpdatedAt());

      // Adicione aqui dados específicos do negócio da confeitaria
      // Por exemplo: pedidos, produtos favoritos, etc.
      dashboard.put("recentActivity", "No recent activity"); // Placeholder

      return ResponseEntity.ok(dashboard);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("DASHBOARD_ERROR", e.getMessage()));
    }
  }

  // Configurações da conta
  @GetMapping("/settings")
  public ResponseEntity<?> getAccountSettings(@RequestHeader("Authorization") String authHeader) {
    try {
      User currentUser = getCurrentUser(authHeader);

      Map<String, Object> settings = new HashMap<>();
      settings.put("username", currentUser.getUsername());
      settings.put("email", currentUser.getEmail());
      settings.put("firstName", currentUser.getFirstName());
      settings.put("lastName", currentUser.getLastName());
      settings.put("accountEnabled", currentUser.isEnabled());
      settings.put("role", currentUser.getRole());

      // Configurações de preferências (podem ser expandidas)
      Map<String, Object> preferences = new HashMap<>();
      preferences.put("emailNotifications", true); // Placeholder
      preferences.put("smsNotifications", false); // Placeholder
      preferences.put("theme", "light"); // Placeholder

      settings.put("preferences", preferences);

      return ResponseEntity.ok(settings);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("SETTINGS_ERROR", e.getMessage()));
    }
  }

  // Informações da conta
  @GetMapping("/account-info")
  public ResponseEntity<?> getAccountInfo(@RequestHeader("Authorization") String authHeader) {
    try {
      User currentUser = getCurrentUser(authHeader);

      Map<String, Object> accountInfo = new HashMap<>();
      accountInfo.put("id", currentUser.getId());
      accountInfo.put("username", currentUser.getUsername());
      accountInfo.put("email", currentUser.getEmail());
      accountInfo.put("fullName", currentUser.getFullName());
      accountInfo.put("role", currentUser.getRole());
      accountInfo.put("status", currentUser.isEnabled() ? "Active" : "Inactive");
      accountInfo.put("createdAt", currentUser.getCreatedAt());
      accountInfo.put("updatedAt", currentUser.getUpdatedAt());

      // Informações de segurança
      Map<String, Object> securityInfo = new HashMap<>();
      securityInfo.put("accountNonExpired", currentUser.isAccountNonExpired());
      securityInfo.put("accountNonLocked", currentUser.isAccountNonLocked());
      securityInfo.put("credentialsNonExpired", currentUser.isCredentialsNonExpired());

      accountInfo.put("security", securityInfo);

      return ResponseEntity.ok(accountInfo);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("ACCOUNT_INFO_ERROR", e.getMessage()));
    }
  }

  // Método auxiliar para obter o usuário atual do token
  private User getCurrentUser(String authHeader) throws Exception {
    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
      throw new Exception("Invalid authorization header");
    }

    String token = authHeader.substring(7);
    String username = jwtTokenUtil.getUsernameFromToken(token);

    return userService.findByUsername(username)
        .orElseThrow(() -> new Exception("User not found"));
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
    userInfo.put("updatedAt", user.getUpdatedAt());
    return userInfo;
  }
}

