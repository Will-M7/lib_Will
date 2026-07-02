package com.libwill.tienda.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.libwill.tienda.client.AuditoriaClient;
import com.libwill.tienda.dto.AuditoriaEventoRequest;
import com.libwill.tienda.dto.TerminalPosRequest;
import com.libwill.tienda.entity.EstadoTienda;
import com.libwill.tienda.entity.TerminalPos;
import com.libwill.tienda.entity.Tienda;
import com.libwill.tienda.exception.ResourceNotFoundException;
import com.libwill.tienda.repository.TerminalPosRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TerminalPosServiceTest {

    @Mock
    private TiendaService tiendaService;

    @Mock
    private TerminalPosRepository terminalPosRepository;

    @Mock
    private AuditoriaClientService auditoriaClientService;

    @Mock
    private AuditoriaClient auditoriaClient;

    @Test
    void obtieneTerminalSoloSiPerteneceALaTienda() {
        TerminalPosService service = new TerminalPosService(tiendaService, terminalPosRepository, auditoriaClientService);
        when(tiendaService.findEntity(1L)).thenReturn(tienda());
        when(terminalPosRepository.findByIdAndTiendaId(10L, 1L)).thenReturn(Optional.of(terminal()));

        var response = service.obtener(1L, 10L);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.tiendaId()).isEqualTo(1L);
        assertThat(response.codigo()).isEqualTo("POS-CAJA-01");
    }

    @Test
    void lanzaNotFoundSiTerminalNoPerteneceALaTienda() {
        TerminalPosService service = new TerminalPosService(tiendaService, terminalPosRepository, auditoriaClientService);
        when(tiendaService.findEntity(1L)).thenReturn(tienda());
        when(terminalPosRepository.findByIdAndTiendaId(99L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtener(1L, 99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("No existe terminal 99 para tienda 1");
    }

    @Test
    void auditaCreacionDeTerminal() {
        TerminalPosService service = new TerminalPosService(tiendaService, terminalPosRepository, auditoriaClientService);
        when(tiendaService.findEntity(1L)).thenReturn(tienda());
        when(terminalPosRepository.existsByTiendaIdAndCodigo(1L, "POS-CAJA-03")).thenReturn(false);
        when(terminalPosRepository.save(any(TerminalPos.class))).thenAnswer(invocation -> {
            TerminalPos terminal = invocation.getArgument(0);
            terminal.setId(33L);
            return terminal;
        });

        var response = service.crear(1L, new TerminalPosRequest("POS-CAJA-03", "Caja 03", true));

        assertThat(response.id()).isEqualTo(33L);
        verify(auditoriaClientService).registrar(any(AuditoriaEventoRequest.class));
    }

    @Test
    void auditoriaFallidaNoRompeCreacionTerminal() {
        TerminalPosService service = new TerminalPosService(tiendaService, terminalPosRepository, auditoriaClientService);
        when(tiendaService.findEntity(1L)).thenReturn(tienda());
        when(terminalPosRepository.existsByTiendaIdAndCodigo(1L, "POS-CAJA-03")).thenReturn(false);
        when(terminalPosRepository.save(any(TerminalPos.class))).thenAnswer(invocation -> {
            TerminalPos terminal = invocation.getArgument(0);
            terminal.setId(33L);
            return terminal;
        });
        TerminalPosService serviceConAuditoriaReal = new TerminalPosService(
                tiendaService,
                terminalPosRepository,
                new AuditoriaClientService(auditoriaClient)
        );
        doThrow(new RuntimeException("auditoria no disponible"))
                .when(auditoriaClient).registrar(any(AuditoriaEventoRequest.class));

        var response = serviceConAuditoriaReal.crear(1L, new TerminalPosRequest("POS-CAJA-03", "Caja 03", true));

        assertThat(response.id()).isEqualTo(33L);
    }

    private Tienda tienda() {
        return Tienda.builder()
                .id(1L)
                .codigo("TDA-CENTRAL")
                .nombre("Tienda Central")
                .estado(EstadoTienda.ACTIVA)
                .atiendeOnline(true)
                .permiteVentaOffline(true)
                .build();
    }

    private TerminalPos terminal() {
        return TerminalPos.builder()
                .id(10L)
                .tiendaId(1L)
                .codigo("POS-CAJA-01")
                .nombre("Caja Central 01")
                .activo(true)
                .build();
    }
}
