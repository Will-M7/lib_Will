package com.libwill.auth.controller;

import com.libwill.auth.dto.*;
import com.libwill.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController @RequiredArgsConstructor @RequestMapping("/api/auth")
public class AuthController {
  private final AuthService service;
  @PostMapping("/login") public LoginResponse login(@Valid @RequestBody LoginRequest r){ return service.login(r); }
  @PostMapping("/register") public UsuarioResponse register(@Valid @RequestBody RegisterRequest r){ return service.register(r); }
  @GetMapping("/me") public UsuarioResponse me(Authentication authentication){ return service.me(authentication.getName()); }
  @PostMapping("/admin/usuarios")
  public UsuarioResponse createAdministrativeUser(@Valid @RequestBody AdminCreateUserRequest request) {
    return service.createAdministrativeUser(request);
  }
  @GetMapping("/health") public String health(){ return "auth-service OK"; }
}
