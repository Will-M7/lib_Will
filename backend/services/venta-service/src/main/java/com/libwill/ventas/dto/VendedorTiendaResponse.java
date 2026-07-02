package com.libwill.ventas.dto;
import java.util.List;
public record VendedorTiendaResponse(Long usuarioId,String nombre,String email,List<Long> tiendaIds,Boolean activo) {}
