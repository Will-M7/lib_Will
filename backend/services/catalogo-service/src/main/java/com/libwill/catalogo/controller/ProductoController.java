package com.libwill.catalogo.controller;

import com.libwill.catalogo.dto.ProductoRequest;
import com.libwill.catalogo.dto.ProductoResponse;
import com.libwill.catalogo.dto.ProductoPublicoResponse;
import com.libwill.catalogo.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "Catalogo general de productos de LibWill")
public class ProductoController {

    private final ProductoService productoService;

    @GetMapping("/publicos")
    public List<ProductoPublicoResponse> listarPublicos() { return productoService.listarPublicos(); }

    @GetMapping("/publicos/{id}")
    public ProductoPublicoResponse obtenerPublico(@PathVariable Long id) { return productoService.obtenerPublico(id); }

    @GetMapping
    @Operation(summary = "Listar productos")
    public List<ProductoResponse> listar() {
        return productoService.listar();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener producto por ID")
    public ProductoResponse obtener(@PathVariable Long id) {
        return productoService.obtenerPorId(id);
    }

    @GetMapping("/sku/{sku}")
    @Operation(summary = "Obtener producto por SKU")
    public ProductoResponse obtenerPorSku(@PathVariable String sku) {
        return productoService.obtenerPorSku(sku);
    }

    @PostMapping
    @Operation(summary = "Crear producto")
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest request) {
        ProductoResponse response = productoService.crear(request);
        return ResponseEntity.created(URI.create("/api/productos/" + response.id())).body(response);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar producto")
    public ProductoResponse actualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProductoRequest request
    ) {
        return productoService.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Desactivar producto")
    public ProductoResponse desactivar(@PathVariable Long id) {
        return productoService.desactivar(id);
    }
}
