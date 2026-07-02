package com.libwill.auth.entity;

import jakarta.persistence.*;
import java.util.*;
import lombok.*;

@Getter @Setter @Builder @NoArgsConstructor @AllArgsConstructor
@Entity @Table(name = "usuarios")
public class Usuario {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
  @Column(nullable = false, unique = true, length = 80) private String username;
  @Column(nullable = false, unique = true, length = 160) private String email;
  @Column(nullable = false) private String password;
  @Column(nullable = false) private Boolean enabled;
  @Column(length = 120) private String nombres;
  @Column(length = 120) private String apellidos;
  @Builder.Default
  @ManyToMany(fetch = FetchType.EAGER)
  @JoinTable(name = "usuarios_roles", joinColumns = @JoinColumn(name = "usuario_id"), inverseJoinColumns = @JoinColumn(name = "rol_id"))
  private Set<Rol> roles = new LinkedHashSet<>();
}
