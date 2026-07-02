package com.libwill.tienda.service;
import java.util.*; import org.springframework.security.access.AccessDeniedException; import org.springframework.security.core.Authentication; import org.springframework.security.oauth2.jwt.Jwt; import org.springframework.stereotype.Service;
@Service public class TiendaScopeService {
 public boolean admin(Authentication a){return a!=null&&a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_ADMIN")||x.getAuthority().equals("ROLE_INTERNAL"));}
 public List<Long> tiendas(Authentication a){if(a==null||!(a.getPrincipal() instanceof Jwt jwt)||!(jwt.getClaims().get("tiendaIds") instanceof List<?> xs))return List.of();return xs.stream().map(x->x instanceof Number n?n.longValue():Long.valueOf(x.toString())).toList();}
 public void validar(Long tiendaId,Authentication a){if(!admin(a)&&!tiendas(a).contains(tiendaId))throw new AccessDeniedException("No tiene alcance para la tienda "+tiendaId);}
}
