package com.libwill.delivery.service;
import com.libwill.delivery.client.VentaContextClient; import lombok.RequiredArgsConstructor; import lombok.extern.slf4j.Slf4j; import org.springframework.stereotype.Service;
@Service @RequiredArgsConstructor @Slf4j public class VentaEntregaIntegrationService {private final VentaContextClient client;public void marcarEntregada(Long ventaId){try{client.marcarEntregada(ventaId);}catch(RuntimeException e){log.warn("Delivery entregado, pero no se pudo actualizar venta {}: {}",ventaId,e.getMessage());}}}
