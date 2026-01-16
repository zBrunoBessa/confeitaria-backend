package com.brunobessa.confeitaria.service;

import com.brunobessa.confeitaria.entity.User;
import com.brunobessa.confeitaria.repository.UserRepository;
import com.brunobessa.confeitaria.dto.UserRegistrationDto;
import com.brunobessa.confeitaria.dto.UserUpdateDto;
import com.brunobessa.confeitaria.exception.UserAlreadyExistsException;
import com.brunobessa.confeitaria.exception.UserNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService {

  @Autowired
  private UserRepository userRepository;

  @Autowired
  private PasswordEncoder passwordEncoder;

  public User createUser(UserRegistrationDto registrationDto) {
    if (userRepository.existsByUsername(registrationDto.getUsername())) {
      throw new UserAlreadyExistsException("Username already exists: " + registrationDto.getUsername());
    }

    if (userRepository.existsByEmail(registrationDto.getEmail())) {
      throw new UserAlreadyExistsException("Email already exists: " + registrationDto.getEmail());
    }

    User user = User.builder()
        .username(registrationDto.getUsername())
        .email(registrationDto.getEmail())
        .password(passwordEncoder.encode(registrationDto.getPassword()))
        .firstName(registrationDto.getFirstName())
        .lastName(registrationDto.getLastName())
        .role(registrationDto.getRole() != null ? registrationDto.getRole() : User.Role.USER)
        .enabled(true)
        .accountNonExpired(true)
        .accountNonLocked(true)
        .credentialsNonExpired(true)
        .build();

    return userRepository.save(user);
  }

  public User createAdmin(String username, String email, String password, String firstName, String lastName) {
    UserRegistrationDto dto = new UserRegistrationDto();
    dto.setUsername(username);
    dto.setEmail(email);
    dto.setPassword(password);
    dto.setFirstName(firstName);
    dto.setLastName(lastName);
    dto.setRole(User.Role.ADMIN);

    return createUser(dto);
  }

  @Transactional(readOnly = true)
  public Optional<User> findByUsername(String username) {
    return userRepository.findByUsername(username);
  }

  @Transactional(readOnly = true)
  public Optional<User> findByEmail(String email) {
    return userRepository.findByEmail(email);
  }

  @Transactional(readOnly = true)
  public Optional<User> findById(Long id) {
    return userRepository.findById(id);
  }

  @Transactional(readOnly = true)
  public List<User> findAllUsers() {
    return userRepository.findAll();
  }

  @Transactional(readOnly = true)
  public List<User> findUsersByRole(User.Role role) {
    return userRepository.findByRole(role);
  }

  @Transactional(readOnly = true)
  public List<User> findActiveUsers() {
    return userRepository.findByEnabledTrue();
  }

  @Transactional(readOnly = true)
  public List<User> findInactiveUsers() {
    return userRepository.findByEnabledFalse();
  }

  @Transactional(readOnly = true)
  public List<User> searchUsersByName(String name) {
    return userRepository.findByNameContaining(name);
  }

  @Transactional(readOnly = true)
  public long countUsersByRole(User.Role role) {
    return userRepository.countByRole(role);
  }

  public User updateUser(Long id, UserUpdateDto updateDto) {
    User user = userRepository.findById(id)
        .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));

    if (updateDto.getFirstName() != null) {
      user.setFirstName(updateDto.getFirstName());
    }

    if (updateDto.getLastName() != null) {
      user.setLastName(updateDto.getLastName());
    }

    if (updateDto.getEmail() != null && !updateDto.getEmail().equals(user.getEmail())) {
      if (userRepository.existsByEmail(updateDto.getEmail())) {
        throw new UserAlreadyExistsException("Email already exists: " + updateDto.getEmail());
      }
      user.setEmail(updateDto.getEmail());
    }

    if (updateDto.getEnabled() != null) {
      user.setEnabled(updateDto.getEnabled());
    }

    return userRepository.save(user);
  }

  public User changePassword(Long id, String oldPassword, String newPassword) {
    User user = userRepository.findById(id)
        .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));

    if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
      throw new IllegalArgumentException("Old password is incorrect");
    }

    user.setPassword(passwordEncoder.encode(newPassword));
    return userRepository.save(user);
  }

  public User changeUserRole(Long id, User.Role newRole) {
    User user = userRepository.findById(id)
        .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));

    user.setRole(newRole);
    return userRepository.save(user);
  }

  public void enableUser(Long id) {
    User user = userRepository.findById(id)
        .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));

    user.setEnabled(true);
    userRepository.save(user);
  }

  public void disableUser(Long id) {
    User user = userRepository.findById(id)
        .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));

    user.setEnabled(false);
    userRepository.save(user);
  }

  public void deleteUser(Long id) {
    if (!userRepository.existsById(id)) {
      throw new UserNotFoundException("User not found with id: " + id);
    }
    userRepository.deleteById(id);
  }

  @Transactional(readOnly = true)
  public boolean existsByUsername(String username) {
    return userRepository.existsByUsername(username);
  }

  @Transactional(readOnly = true)
  public boolean existsByEmail(String email) {
    return userRepository.existsByEmail(email);
  }
}

