package com.libwill.catalogo.service;

import com.libwill.catalogo.dto.CategoriaResponse;
import com.libwill.catalogo.dto.AuditoriaEventoRequest;
import com.libwill.catalogo.dto.ProductoRequest;
import com.libwill.catalogo.dto.ProductoResponse;
import com.libwill.catalogo.dto.ProductoPublicoResponse;
import com.libwill.catalogo.entity.Categoria;
import com.libwill.catalogo.entity.Producto;
import com.libwill.catalogo.entity.TipoProducto;
import com.libwill.catalogo.exception.BusinessException;
import com.libwill.catalogo.exception.ResourceNotFoundException;
import com.libwill.catalogo.repository.ProductoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaService categoriaService;
    private final AuditoriaClientService auditoria;

    @Transactional(readOnly = true)
    public List<ProductoResponse> listar() {
        return productoRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductoPublicoResponse> listarPublicos() {
        return productoRepository.findByActivoTrueAndVisibleWebTrueOrderByNombreAsc().stream().map(this::toPublicResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductoPublicoResponse obtenerPublico(Long id) {
        Producto producto = buscarEntidad(id);
        if (!Boolean.TRUE.equals(producto.getActivo()) || !Boolean.TRUE.equals(producto.getVisibleWeb())) {
            throw new ResourceNotFoundException("Producto publico no encontrado con id " + id);
        }
        return toPublicResponse(producto);
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtenerPorId(Long id) {
        return toResponse(buscarEntidad(id));
    }

    @Transactional(readOnly = true)
    public ProductoResponse obtenerPorSku(String sku) {
        return productoRepository.findBySku(normalizarCodigo(sku))
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con SKU " + sku));
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        Categoria categoria = categoriaService.buscarEntidad(request.categoriaId());
        validar(request, null);
        Producto producto = Producto.builder()
                .nombre(request.nombre().trim())
                .descripcion(limpiar(request.descripcion()))
                .sku(normalizarCodigo(request.sku()))
                .codigoBarras(limpiar(request.codigoBarras()))
                .presentacion(limpiar(request.presentacion()))
                .categoriaId(categoria.getId())
                .precioMinorista(request.precioMinorista())
                .precioMayorista(request.precioMayorista())
                .precioCosto(request.precioCosto())
                .precioSinIgv(request.precioSinIgv())
                .precioMayoristaSinIgv(request.precioMayoristaSinIgv())
                .unidadMedidaSunat(normalizarCodigo(request.unidadMedidaSunat()))
                .tipoAfectacionIgv(request.tipoAfectacionIgv().trim())
                .imagenUrl(limpiar(request.imagenUrl()))
                .tipoProducto(request.tipoProducto())
                .autor(limpiar(request.autor()))
                .editorial(limpiar(request.editorial()))
                .isbn(limpiar(request.isbn()))
                .visibleWeb(request.visibleWeb() == null ? Boolean.FALSE : request.visibleWeb())
                .activo(request.activo() == null ? Boolean.TRUE : request.activo())
                .createdBy("system")
                .updatedBy("system")
                .build();
        ProductoResponse response = toResponse(productoRepository.save(producto), categoria);
        auditar("PRODUCTO_CREADO", response, null, response.activo(), response.visibleWeb(), null);
        return response;
    }

    @Transactional
    public ProductoResponse actualizar(Long id, ProductoRequest request) {
        Producto producto = buscarEntidad(id);
        Categoria categoria = categoriaService.buscarEntidad(request.categoriaId());
        validar(request, id);

        Boolean activoAnterior = producto.getActivo();
        Boolean visibleWebAnterior = producto.getVisibleWeb();

        producto.setNombre(request.nombre().trim());
        producto.setDescripcion(limpiar(request.descripcion()));
        producto.setSku(normalizarCodigo(request.sku()));
        producto.setCodigoBarras(limpiar(request.codigoBarras()));
        producto.setPresentacion(limpiar(request.presentacion()));
        producto.setCategoriaId(categoria.getId());
        producto.setPrecioMinorista(request.precioMinorista());
        producto.setPrecioMayorista(request.precioMayorista());
        producto.setPrecioCosto(request.precioCosto());
        producto.setPrecioSinIgv(request.precioSinIgv());
        producto.setPrecioMayoristaSinIgv(request.precioMayoristaSinIgv());
        producto.setUnidadMedidaSunat(normalizarCodigo(request.unidadMedidaSunat()));
        producto.setTipoAfectacionIgv(request.tipoAfectacionIgv().trim());
        producto.setImagenUrl(limpiar(request.imagenUrl()));
        producto.setTipoProducto(request.tipoProducto());
        producto.setAutor(limpiar(request.autor()));
        producto.setEditorial(limpiar(request.editorial()));
        producto.setIsbn(limpiar(request.isbn()));
        producto.setVisibleWeb(request.visibleWeb() == null ? producto.getVisibleWeb() : request.visibleWeb());
        producto.setActivo(request.activo() == null ? producto.getActivo() : request.activo());
        producto.setUpdatedBy("system");
        ProductoResponse response = toResponse(productoRepository.save(producto), categoria);
        String accion = (!java.util.Objects.equals(activoAnterior, response.activo())
                || !java.util.Objects.equals(visibleWebAnterior, response.visibleWeb()))
                ? "PRODUCTO_VISIBILIDAD_ACTUALIZADA"
                : "PRODUCTO_ACTUALIZADO";
        auditar(accion, response, activoAnterior, response.activo(), response.visibleWeb(), null);
        return response;
    }

    @Transactional
    public ProductoResponse desactivar(Long id) {
        Producto producto = buscarEntidad(id);
        producto.setActivo(false);
        producto.setVisibleWeb(false);
        producto.setUpdatedBy("system");
        ProductoResponse response = toResponse(productoRepository.save(producto));
        auditar("PRODUCTO_VISIBILIDAD_ACTUALIZADA", response, true, false, false, null);
        return response;
    }

    Producto buscarEntidad(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado con id " + id));
    }

    private void validar(ProductoRequest request, Long idActual) {
        validarUnico(productoRepository.findBySku(normalizarCodigo(request.sku())), idActual,
                "Ya existe un producto con SKU " + request.sku());
        String codigoBarras = limpiar(request.codigoBarras());
        if (codigoBarras != null) {
            validarUnico(productoRepository.findByCodigoBarras(codigoBarras), idActual,
                    "Ya existe un producto con codigo de barras " + request.codigoBarras());
        }
        String isbn = limpiar(request.isbn());
        if (isbn != null) {
            validarUnico(productoRepository.findByIsbn(isbn), idActual,
                    "Ya existe un producto con ISBN " + request.isbn());
        }

        if (request.tipoProducto() != TipoProducto.LIBRO
                && (StringUtils.hasText(request.autor())
                || StringUtils.hasText(request.editorial())
                || StringUtils.hasText(request.isbn()))) {
            throw new BusinessException("autor, editorial e isbn solo aplican a productos de tipo LIBRO");
        }
    }

    private void validarUnico(java.util.Optional<Producto> encontrado, Long idActual, String mensaje) {
        encontrado.filter(producto -> !producto.getId().equals(idActual))
                .ifPresent(producto -> { throw new BusinessException(mensaje); });
    }

    private String normalizarCodigo(String value) {
        return value.trim().toUpperCase(java.util.Locale.ROOT);
    }

    private String limpiar(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private ProductoResponse toResponse(Producto producto) {
        return toResponse(producto, categoriaService.buscarEntidad(producto.getCategoriaId()));
    }

    private ProductoResponse toResponse(Producto producto, Categoria categoria) {
        CategoriaResponse categoriaResponse = new CategoriaResponse(
                categoria.getId(), categoria.getNombre(), categoria.getDescripcion(), categoria.getActivo());
        return new ProductoResponse(
                producto.getId(), producto.getNombre(), producto.getDescripcion(), producto.getSku(),
                producto.getCodigoBarras(), producto.getPresentacion(), categoriaResponse,
                producto.getCategoriaId(), producto.getPrecioMinorista(), producto.getPrecioMayorista(),
                producto.getPrecioCosto(), producto.getPrecioSinIgv(),
                producto.getPrecioMayoristaSinIgv(), producto.getUnidadMedidaSunat(),
                producto.getTipoAfectacionIgv(), producto.getImagenUrl(), producto.getTipoProducto(),
                producto.getAutor(), producto.getEditorial(), producto.getIsbn(),
                producto.getVisibleWeb(), producto.getActivo(), producto.getCreatedAt(),
                producto.getUpdatedAt(), producto.getCreatedBy(), producto.getUpdatedBy());
    }

    private ProductoPublicoResponse toPublicResponse(Producto producto) {
        Categoria categoria = categoriaService.buscarEntidad(producto.getCategoriaId());
        String descripcion = producto.getDescripcion();
        String corta = descripcion == null ? null : descripcion.substring(0, Math.min(descripcion.length(), 240));
        return new ProductoPublicoResponse(producto.getId(), producto.getNombre(), producto.getImagenUrl(),
                producto.getPrecioMinorista(), corta,
                new ProductoPublicoResponse.CategoriaPublicaResponse(categoria.getId(), categoria.getNombre()),
                producto.getActivo(), producto.getVisibleWeb());
    }

    private void auditar(
            String accion,
            ProductoResponse producto,
            Boolean activoAnterior,
            Boolean activoNuevo,
            Boolean visibleWebNuevo,
            String errorMensaje
    ) {
        auditoria.registrar(new AuditoriaEventoRequest(
                "catalogo-service",
                accion,
                "Producto",
                String.valueOf(producto.id()),
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                activoAnterior == null ? null : "activo=" + activoAnterior,
                "activo=" + activoNuevo + ",visibleWeb=" + visibleWebNuevo,
                errorMensaje == null ? "EXITOSO" : "FALLIDO",
                "{\"sku\":\"" + producto.sku() + "\",\"nombre\":\"" + producto.nombre() + "\"}",
                errorMensaje
        ));
    }
}
