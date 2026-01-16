package com.brunobessa.confeitaria.controller;

import com.brunobessa.confeitaria.config.JwtTokenUtil;
import com.brunobessa.confeitaria.entity.User;
import com.brunobessa.confeitaria.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/debug")
@CrossOrigin(origins = "*", maxAge = 3600)
public class DebugController {

  @Autowired
  private JwtTokenUtil jwtTokenUtil;

  @Autowired
  private UserService userService;

  @GetMapping("/token")
  public ResponseEntity<?> debugToken(@RequestHeader(value = "Authorization", required = false) String authHeader) {
    Map<String, Object> debug = new HashMap<>();

    try {
      debug.put("authHeaderPresent", authHeader != null);
      debug.put("authHeader", authHeader);

      if (authHeader != null && authHeader.startsWith("Bearer ")) {
        String token = authHeader.substring(7);
        debug.put("tokenExtracted", true);
        debug.put("tokenLength", token.length());

        try {
          String username = jwtTokenUtil.getUsernameFromToken(token);
          debug.put("usernameFromToken", username);

          User user = userService.findByUsername(username).orElse(null);
          if (user != null) {
            debug.put("userFound", true);
            debug.put("userId", user.getId());
            debug.put("userRole", user.getRole());
            debug.put("userEnabled", user.isEnabled());
          } else {
            debug.put("userFound", false);
          }

        } catch (Exception e) {
          debug.put("tokenError", e.getMessage());
        }
      } else {
        debug.put("tokenExtracted", false);
        debug.put("reason", "Header missing or doesn't start with 'Bearer '");
      }

    } catch (Exception e) {
      debug.put("generalError", e.getMessage());
    }

    return ResponseEntity.ok(debug);
  }

  @GetMapping("/headers")
  public ResponseEntity<?> debugHeaders(@RequestHeader Map<String, String> headers) {
    Map<String, Object> debug = new HashMap<>();
    debug.put("allHeaders", headers);
    debug.put("authorizationHeader", headers.get("authorization"));
    debug.put("authorizationHeaderLowerCase", headers.get("Authorization"));

    return ResponseEntity.ok(debug);
  }

  @PostMapping("/test-auth")
  public ResponseEntity<?> testAuth(@RequestBody Map<String, String> body) {
    try {
      String username = body.get("username");
      String password = body.get("password");

      // Simular o processo de login
      User user = userService.findByUsername(username).orElse(null);
      Map<String, Object> result = new HashMap<>();

      if (user != null) {
        result.put("userExists", true);
        result.put("userEnabled", user.isEnabled());
        result.put("userRole", user.getRole());
        result.put("userEmail", user.getEmail());
        result.put("userFirstName", user.getFirstName());
        result.put("userLastName", user.getLastName());
      } else {
        result.put("userExists", false);
      }

      return ResponseEntity.ok(result);

    } catch (Exception e) {
      Map<String, Object> error = new HashMap<>();
      error.put("error", e.getMessage());
      return ResponseEntity.badRequest().body(error);
    }
  }
}

