package com.brunobessa.confeitaria.controller;

import com.brunobessa.confeitaria.dto.UserRegistrationDto;
import com.brunobessa.confeitaria.dto.UserUpdateDto;
import com.brunobessa.confeitaria.entity.User;
import com.brunobessa.confeitaria.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AdminController {

  @Autowired
  private UserService userService;

  // Dashboard - Estatísticas gerais
  @GetMapping("/dashboard")
  public ResponseEntity<?> getDashboard() {
    try {
      Map<String, Object> dashboard = new HashMap<>();

      long totalUsers = userService.findAllUsers().size();
      long totalAdmins = userService.countUsersByRole(User.Role.ADMIN);
      long totalRegularUsers = userService.countUsersByRole(User.Role.USER);
      long activeUsers = userService.findActiveUsers().size();
      long inactiveUsers = userService.findInactiveUsers().size();

      dashboard.put("totalUsers", totalUsers);
      dashboard.put("totalAdmins", totalAdmins);
      dashboard.put("totalRegularUsers", totalRegularUsers);
      dashboard.put("activeUsers", activeUsers);
      dashboard.put("inactiveUsers", inactiveUsers);

      return ResponseEntity.ok(dashboard);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("DASHBOARD_ERROR", e.getMessage()));
    }
  }

  // Gerenciamento de Usuários
  @GetMapping("/users")
  public ResponseEntity<?> getAllUsers(
      @RequestParam(required = false) String role,
      @RequestParam(required = false) Boolean enabled,
      @RequestParam(required = false) String search) {
    try {
      List<User> users;

      if (search != null && !search.trim().isEmpty()) {
        users = userService.searchUsersByName(search.trim());
      } else if (role != null) {
        User.Role userRole = User.Role.valueOf(role.toUpperCase());
        users = userService.findUsersByRole(userRole);
      } else if (enabled != null) {
        users = enabled ? userService.findActiveUsers() : userService.findInactiveUsers();
      } else {
        users = userService.findAllUsers();
      }

      List<Map<String, Object>> userList = users.stream()
          .map(this::createUserResponse)
          .collect(Collectors.toList());

      return ResponseEntity.ok(userList);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("USERS_FETCH_ERROR", e.getMessage()));
    }
  }

  @GetMapping("/users/{id}")
  public ResponseEntity<?> getUserById(@PathVariable Long id) {
    try {
      User user = userService.findById(id)
          .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

      return ResponseEntity.ok(createUserResponse(user));

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("USER_FETCH_ERROR", e.getMessage()));
    }
  }

  @PostMapping("/users")
  public ResponseEntity<?> createUser(@Valid @RequestBody UserRegistrationDto registrationDto) {
    try {
      User user = userService.createUser(registrationDto);

      Map<String, Object> response = new HashMap<>();
      response.put("message", "User created successfully");
      response.put("user", createUserResponse(user));

      return ResponseEntity.ok(response);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("USER_CREATION_ERROR", e.getMessage()));
    }
  }

  @PutMapping("/users/{id}")
  public ResponseEntity<?> updateUser(@PathVariable Long id, @Valid @RequestBody UserUpdateDto updateDto) {
    try {
      User user = userService.updateUser(id, updateDto);

      Map<String, Object> response = new HashMap<>();
      response.put("message", "User updated successfully");
      response.put("user", createUserResponse(user));

      return ResponseEntity.ok(response);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("USER_UPDATE_ERROR", e.getMessage()));
    }
  }

  @PutMapping("/users/{id}/role")
  public ResponseEntity<?> changeUserRole(@PathVariable Long id, @RequestParam String role) {
    try {
      User.Role newRole = User.Role.valueOf(role.toUpperCase());
      User user = userService.changeUserRole(id, newRole);

      Map<String, Object> response = new HashMap<>();
      response.put("message", "User role updated successfully");
      response.put("user", createUserResponse(user));

      return ResponseEntity.ok(response);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("ROLE_UPDATE_ERROR", e.getMessage()));
    }
  }

  @PutMapping("/users/{id}/enable")
  public ResponseEntity<?> enableUser(@PathVariable Long id) {
    try {
      userService.enableUser(id);

      Map<String, String> response = new HashMap<>();
      response.put("message", "User enabled successfully");

      return ResponseEntity.ok(response);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("USER_ENABLE_ERROR", e.getMessage()));
    }
  }

  @PutMapping("/users/{id}/disable")
  public ResponseEntity<?> disableUser(@PathVariable Long id) {
    try {
      userService.disableUser(id);

      Map<String, String> response = new HashMap<>();
      response.put("message", "User disabled successfully");

      return ResponseEntity.ok(response);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("USER_DISABLE_ERROR", e.getMessage()));
    }
  }

  @DeleteMapping("/users/{id}")
  public ResponseEntity<?> deleteUser(@PathVariable Long id) {
    try {
      userService.deleteUser(id);

      Map<String, String> response = new HashMap<>();
      response.put("message", "User deleted successfully");

      return ResponseEntity.ok(response);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("USER_DELETE_ERROR", e.getMessage()));
    }
  }

  // Relatórios e Estatísticas
  @GetMapping("/reports/users-by-role")
  public ResponseEntity<?> getUsersByRole() {
    try {
      Map<String, Object> report = new HashMap<>();

      report.put("admins", userService.findUsersByRole(User.Role.ADMIN).stream()
          .map(this::createUserResponse).collect(Collectors.toList()));
      report.put("users", userService.findUsersByRole(User.Role.USER).stream()
          .map(this::createUserResponse).collect(Collectors.toList()));

      return ResponseEntity.ok(report);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("REPORT_ERROR", e.getMessage()));
    }
  }

  @GetMapping("/reports/user-statistics")
  public ResponseEntity<?> getUserStatistics() {
    try {
      Map<String, Object> stats = new HashMap<>();

      List<User> allUsers = userService.findAllUsers();

      stats.put("totalUsers", allUsers.size());
      stats.put("activeUsers", userService.findActiveUsers().size());
      stats.put("inactiveUsers", userService.findInactiveUsers().size());
      stats.put("adminCount", userService.countUsersByRole(User.Role.ADMIN));
      stats.put("userCount", userService.countUsersByRole(User.Role.USER));

      // Estatísticas por mês (usuários criados recentemente)
      long recentUsers = allUsers.stream()
          .filter(user -> user.getCreatedAt() != null &&
              user.getCreatedAt().isAfter(java.time.LocalDateTime.now().minusDays(30)))
          .count();
      stats.put("recentUsers", recentUsers);

      return ResponseEntity.ok(stats);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("STATISTICS_ERROR", e.getMessage()));
    }
  }

  // Configurações do Sistema
  @GetMapping("/settings")
  public ResponseEntity<?> getSystemSettings() {
    try {
      Map<String, Object> settings = new HashMap<>();
      settings.put("systemName", "Confeitaria Management System");
      settings.put("version", "1.0.0");
      settings.put("allowUserRegistration", true);
      settings.put("defaultUserRole", "USER");

      return ResponseEntity.ok(settings);

    } catch (Exception e) {
      return ResponseEntity.badRequest().body(createErrorResponse("SETTINGS_ERROR", e.getMessage()));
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
    userInfo.put("accountNonExpired", user.isAccountNonExpired());
    userInfo.put("accountNonLocked", user.isAccountNonLocked());
    userInfo.put("credentialsNonExpired", user.isCredentialsNonExpired());
    userInfo.put("createdAt", user.getCreatedAt());
    userInfo.put("updatedAt", user.getUpdatedAt());
    return userInfo;
  }
}

