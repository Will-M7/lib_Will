package com.libwill.delivery;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import com.libwill.delivery.client.AuthClient;
import com.libwill.delivery.dto.*;
import com.libwill.delivery.entity.*;
import com.libwill.delivery.repository.*;
import com.libwill.delivery.service.*;
import java.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class DeliveryServiceTest {
 @Mock SolicitudRepartidorRepository solicitudes; @Mock RepartidorRepository repartidores; @Mock AuthClient auth; @Mock AuditoriaService auditoria;
 DeliveryService service;
 @BeforeEach void setup(){service=new DeliveryService(solicitudes,repartidores,auth,auditoria);}
 @Test void clienteCreaSolicitudPendiente(){when(repartidores.findByUsuarioId(5L)).thenReturn(Optional.empty());when(solicitudes.existsByUsuarioIdAndEstado(5L,EstadoSolicitudRepartidor.PENDIENTE)).thenReturn(false);when(solicitudes.save(any())).thenAnswer(i->{SolicitudRepartidor s=i.getArgument(0);s.setId(1L);return s;});var out=service.solicitar(request(),token(5L,"ROLE_CLIENTE"));assertThat(out.estado()).isEqualTo(EstadoSolicitudRepartidor.PENDIENTE);verify(auditoria).registrar(eq("SOLICITUD_REPARTIDOR_CREADA"),any(),any(),any(),any(),any());}
 @Test void repartidorNoPuedeVolverASolicitar(){assertThatThrownBy(()->service.solicitar(request(),token(5L,"ROLE_CLIENTE","ROLE_REPARTIDOR"))).isInstanceOf(AccessDeniedException.class);}
 @Test void solicitudPendienteNoSeDuplica(){when(repartidores.findByUsuarioId(5L)).thenReturn(Optional.empty());when(solicitudes.existsByUsuarioIdAndEstado(5L,EstadoSolicitudRepartidor.PENDIENTE)).thenReturn(true);assertThatThrownBy(()->service.solicitar(request(),token(5L,"ROLE_CLIENTE"))).isInstanceOf(com.libwill.delivery.exception.BusinessException.class);}
 private CrearSolicitudRepartidorRequest request(){return new CrearSolicitudRepartidorRequest("Carlos","Ramos","76543210","999888777",TipoVehiculo.MOTO,"ABC-123");}
 private JwtAuthenticationToken token(Long id,String...roles){var jwt=Jwt.withTokenValue("t").header("alg","none").claim("sub","usuario").claim("usuarioId",id).claim("roles",List.of(roles)).build();return new JwtAuthenticationToken(jwt,Arrays.stream(roles).map(SimpleGrantedAuthority::new).toList(),"usuario");}
}
