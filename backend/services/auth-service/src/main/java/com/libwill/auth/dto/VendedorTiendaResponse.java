package com.libwill.auth.dto;
import java.util.List;
public record VendedorTiendaResponse(Long usuarioId, String nombre, String email, List<Long> tiendaIds, Boolean activo) {}
