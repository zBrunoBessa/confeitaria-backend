package com.brunobessa.confeitaria.dto;

import com.brunobessa.confeitaria.entity.User;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JwtResponse {

  private String token;
  private String type = "Bearer";
  private Long id;
  private String username;
  private String email;
  private String firstName;
  private String lastName;
  private User.Role role;

  public JwtResponse(String accessToken, Long id, String username, String email,
      String firstName, String lastName, User.Role role) {
    this.token = accessToken;
    this.id = id;
    this.username = username;
    this.email = email;
    this.firstName = firstName;
    this.lastName = lastName;
    this.role = role;
  }
}

