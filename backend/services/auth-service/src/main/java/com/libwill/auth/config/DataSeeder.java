package com.libwill.auth.config;

import com.libwill.auth.entity.*;
import com.libwill.auth.repository.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
@RequiredArgsConstructor
public class DataSeeder {
  private static final Long CLIENTE_FRONT_USUARIO_ID = 10001L;
  private static final Long REPARTIDOR_FRONT_USUARIO_ID = 10002L;

  private final RolRepository roles;
  private final UsuarioRepository usuarios;
  private final ClienteRepository clientes;
  private final UsuarioTiendaRepository usuariosTiendas;
  private final PasswordEncoder encoder;
  private final JdbcTemplate jdbc;

  @Bean
  CommandLineRunner seed() {
    return args -> {
      Rol admin = rol("ROLE_ADMIN"), vendedor = rol("ROLE_VENDEDOR"), cliente = rol("ROLE_CLIENTE"),
          adminTienda = rol("ROLE_ADMIN_TIENDA"), repartidor = rol("ROLE_REPARTIDOR");

      usuario("admin", "admin@libwill.dev", "admin123", "Admin", "General", Set.of(admin));
      Usuario adminTiendaUser = usuario("admin.tienda", "admin.tienda@libwill.dev", "tienda123", "Admin", "Tienda", Set.of(adminTienda));
      Usuario vendedorUser = usuario("vendedor", "vendedor@libwill.dev", "vendedor123", "Vendedor", "Demo", Set.of(vendedor));
      Usuario vendedor2 = usuario("vendedor2", "vendedor2@libwill.dev", "vendedor123", "Vendedor 2", "Demo", Set.of(vendedor));
      Usuario vendedorNorte = usuario("vendedor.norte", "vendedor.norte@libwill.dev", "vendedor123", "Vendedor", "Norte", Set.of(vendedor));
      Usuario clienteUser = usuario("cliente", "cliente@libwill.dev", "cliente123", "Cliente", "Demo", Set.of(cliente));
      clienteDemo(clienteUser);

      Usuario clienteFront = usuarioDev(CLIENTE_FRONT_USUARIO_ID, "cliente.front", "cliente.front@libwill.dev", "cliente123", "Cliente", "Frontend", Set.of(cliente));
      clienteFrontDemo(clienteFront);
      usuarioDev(REPARTIDOR_FRONT_USUARIO_ID, "repartidor.front", "repartidor.front@libwill.dev", "repartidor123", "Repartidor", "Frontend", Set.of(repartidor));

      usuarioTienda(adminTiendaUser.getId(), 1L);
      usuarioTienda(vendedorUser.getId(), 1L);
      usuarioTienda(vendedor2.getId(), 1L);
      usuarioTienda(vendedorNorte.getId(), 2L);
    };
  }

  private Rol rol(String n) {
    return roles.findByNombre(n).orElseGet(() -> roles.save(Rol.builder().nombre(n).build()));
  }

  private Usuario usuario(String username, String email, String pass, String nombres, String apellidos, Set<Rol> rs) {
    return usuarios.findByUsername(username).orElseGet(() -> usuarios.save(Usuario.builder().username(username).email(email).password(encoder.encode(pass)).enabled(true).nombres(nombres).apellidos(apellidos).roles(rs).build()));
  }

  private Usuario usuarioDev(Long id, String username, String email, String pass, String nombres, String apellidos, Set<Rol> rs) {
    Integer exists = jdbc.queryForObject("select count(*) from usuarios where id = ? or username = ? or email = ?", Integer.class, id, username, email);
    if (exists != null && exists > 0) {
      jdbc.update("update usuarios set id = ?, username = ?, email = ?, password = ?, enabled = true, nombres = ?, apellidos = ? where id = ? or username = ? or email = ?", id, username, email, encoder.encode(pass), nombres, apellidos, id, username, email);
    } else {
      jdbc.update("insert into usuarios (id, username, email, password, enabled, nombres, apellidos) values (?, ?, ?, ?, true, ?, ?)", id, username, email, encoder.encode(pass), nombres, apellidos);
    }
    jdbc.update("delete from usuarios_roles where usuario_id = ?", id);
    rs.forEach(rol -> jdbc.update("insert into usuarios_roles (usuario_id, rol_id) values (?, ?)", id, rol.getId()));
    return usuarios.findByUsername(username).orElseThrow();
  }

  private void clienteDemo(Usuario usuario) {
    Cliente demo = clientes.findByTipoDocumentoAndNumeroDocumento(TipoDocumento.DNI, "76543210").orElseGet(() -> clientes.save(Cliente.builder().tipoDocumento(TipoDocumento.DNI).numeroDocumento("76543210").nombres("Cliente").apellidos("Demo").direccion("Av. Demo 123").correo("cliente.demo@libwill.com").telefono("999888777").activo(true).build()));
    if (!Objects.equals(demo.getUsuarioId(), usuario.getId())) {
      demo.setUsuarioId(usuario.getId());
      clientes.save(demo);
    }
  }

  private void clienteFrontDemo(Usuario usuario) {
    Cliente demo = clientes.findByTipoDocumentoAndNumeroDocumento(TipoDocumento.DNI, "76543211").orElseGet(() -> clientes.save(Cliente.builder().tipoDocumento(TipoDocumento.DNI).numeroDocumento("76543211").nombres("Cliente").apellidos("Frontend").direccion("Av. Frontend 123").correo("cliente.front@libwill.dev").telefono("999888778").activo(true).build()));
    demo.setNombres("Cliente");
    demo.setApellidos("Frontend");
    demo.setDireccion("Av. Frontend 123");
    demo.setCorreo("cliente.front@libwill.dev");
    demo.setTelefono("999888778");
    demo.setActivo(true);
    demo.setUsuarioId(usuario.getId());
    clientes.save(demo);
  }

  private void usuarioTienda(Long usuarioId, Long tiendaId) {
    usuariosTiendas.findByUsuarioIdAndTiendaId(usuarioId, tiendaId).ifPresentOrElse(asignacion -> {
      if (!Boolean.TRUE.equals(asignacion.getActivo())) {
        asignacion.setActivo(true);
        usuariosTiendas.save(asignacion);
      }
    }, () -> usuariosTiendas.save(UsuarioTienda.builder().usuarioId(usuarioId).tiendaId(tiendaId).activo(true).build()));
  }
}