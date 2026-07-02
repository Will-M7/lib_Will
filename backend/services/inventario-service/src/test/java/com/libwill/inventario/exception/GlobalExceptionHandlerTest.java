package com.libwill.inventario.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void optimisticLockConflictReturns409() {
        var response = handler.handleOptimisticLock(new ObjectOptimisticLockingFailureException(
                "StockProducto",
                1L
        ), new MockHttpServletRequest("POST", "/api/inventario/descontar"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().messages())
                .containsExactly("El stock fue modificado por otra operacion. Intente nuevamente.");
    }

    @Test
    void stockConcurrencyExceptionReturns409() {
        var response = handler.handleOptimisticLock(new StockConcurrencyException(
                "El stock fue modificado por otra operacion. Intente nuevamente.",
                new RuntimeException("conflict")
        ), new MockHttpServletRequest("POST", "/api/inventario/reservar"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().messages())
                .containsExactly("El stock fue modificado por otra operacion. Intente nuevamente.");
    }
}
