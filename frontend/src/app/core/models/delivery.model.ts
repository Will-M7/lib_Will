export interface RepartidorPerfil {
  id?: string | number;
  usuarioId?: string | number;
  nombre?: string;
  apellidos?: string;
  documento?: string;
  email?: string;
  telefono?: string;
  tipoVehiculo?: string;
  placa?: string;
  activo?: boolean;
  disponible?: boolean;
  estado?: string;
  latitud?: number;
  longitud?: number;
  actualizadoEn?: string;
  raw?: unknown;
}

export interface DeliverySolicitud {
  id: string | number;
  usuarioId?: string | number;
  ventaId?: string | number;
  codigoSeguimiento?: string;
  estado?: string;
  direccionEntrega?: string;
  clienteNombre?: string;
  repartidorNombre?: string;
  telefonoReceptor?: string;
  montoOfrecido?: number;
  distanciaKm?: number;
  fechaCreacion?: string;
  raw?: unknown;
}

export interface SeguimientoDelivery {
  ventaId?: string | number;
  solicitudId?: string | number;
  estado?: string;
  direccionEntrega?: string;
  repartidorNombre?: string;
  repartidorTelefono?: string;
  tipoVehiculo?: string;
  placa?: string;
  latitud?: number;
  longitud?: number;
  actualizadoEn?: string;
  raw?: unknown;
}

export interface UbicacionRepartidor {
  latitud: number;
  longitud: number;
}

export interface CotizacionDelivery {
  ventaId?: string | number;
  tiendaId?: string | number;
  distanciaKm?: number;
  precioSugerido?: number;
  raw?: unknown;
}

export interface CrearSolicitudDeliveryInput {
  nombreReceptor: string;
  telefonoReceptor: string;
  direccionEntrega: string;
  referenciaEntrega?: string;
  latitudEntrega: number;
  longitudEntrega: number;
  montoOfrecido: number;
}
