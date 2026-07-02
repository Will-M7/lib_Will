package com.libwill.auth.security;

import com.libwill.auth.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service @RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {
  private final UsuarioRepository repo;
  public UserDetails loadUserByUsername(String username) {
    var u = repo.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException(username));
    return User.withUsername(u.getUsername()).password(u.getPassword()).disabled(!u.getEnabled()).authorities(u.getRoles().stream().map(r -> r.getNombre()).toArray(String[]::new)).build();
  }
}
