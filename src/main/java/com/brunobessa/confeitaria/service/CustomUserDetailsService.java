package com.brunobessa.confeitaria.service;

import com.brunobessa.confeitaria.entity.User;
import com.brunobessa.confeitaria.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

  @Autowired
  private UserRepository userRepository;

  @Override
  @Transactional(readOnly = true)
  public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
    User user = userRepository.findByUsername(usernameOrEmail)
        .or(() -> userRepository.findByEmail(usernameOrEmail))
        .orElseThrow(() -> new UsernameNotFoundException("User not found with username or email: " + usernameOrEmail));

    return UserPrincipal.create(user);
  }

  @Transactional(readOnly = true)
  public UserDetails loadUserById(Long id) {
    User user = userRepository.findById(id)
        .orElseThrow(() -> new UsernameNotFoundException("User not found with id: " + id));

    return UserPrincipal.create(user);
  }

  public static class UserPrincipal implements UserDetails {
    private Long id;
    private String username;
    private String email;
    private String password;
    private Collection<? extends GrantedAuthority> authorities;
    private boolean enabled;
    private boolean accountNonExpired;
    private boolean accountNonLocked;
    private boolean credentialsNonExpired;

    public UserPrincipal(Long id, String username, String email, String password,
        Collection<? extends GrantedAuthority> authorities,
        boolean enabled, boolean accountNonExpired,
        boolean accountNonLocked, boolean credentialsNonExpired) {
      this.id = id;
      this.username = username;
      this.email = email;
      this.password = password;
      this.authorities = authorities;
      this.enabled = enabled;
      this.accountNonExpired = accountNonExpired;
      this.accountNonLocked = accountNonLocked;
      this.credentialsNonExpired = credentialsNonExpired;
    }

    public static UserPrincipal create(User user) {
      List<GrantedAuthority> authorities = new ArrayList<>();
      authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));

      return new UserPrincipal(
          user.getId(),
          user.getUsername(),
          user.getEmail(),
          user.getPassword(),
          authorities,
          user.isEnabled(),
          user.isAccountNonExpired(),
          user.isAccountNonLocked(),
          user.isCredentialsNonExpired());
    }

    public Long getId() {
      return id;
    }

    public String getEmail() {
      return email;
    }

    @Override
    public String getUsername() {
      return username;
    }

    @Override
    public String getPassword() {
      return password;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
      return authorities;
    }

    @Override
    public boolean isAccountNonExpired() {
      return accountNonExpired;
    }

    @Override
    public boolean isAccountNonLocked() {
      return accountNonLocked;
    }

    @Override
    public boolean isCredentialsNonExpired() {
      return credentialsNonExpired;
    }

    @Override
    public boolean isEnabled() {
      return enabled;
    }
  }
}

