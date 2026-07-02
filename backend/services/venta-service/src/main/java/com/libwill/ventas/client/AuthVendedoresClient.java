package com.libwill.ventas.client;
import com.libwill.ventas.config.FeignAuthRelayConfig; import com.libwill.ventas.dto.VendedorTiendaResponse; import java.util.List; import org.springframework.cloud.openfeign.FeignClient; import org.springframework.web.bind.annotation.*;
@FeignClient(name="auth-service",contextId="authVendedoresClient",path="/api/auth/internal/tiendas",configuration=FeignAuthRelayConfig.class)
public interface AuthVendedoresClient { @GetMapping("/{tiendaId}/vendedores") List<VendedorTiendaResponse> listar(@PathVariable("tiendaId") Long tiendaId,@RequestHeader("X-Internal-Api-Key") String internalApiKey); }
