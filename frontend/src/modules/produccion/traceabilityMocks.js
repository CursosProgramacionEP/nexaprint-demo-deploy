const timestamp = '2026-01-15T10:30:00';

export const traceabilityMocks = {
  consumos: [
    {
      id: 'demo-consumo-1',
      insumo: 'Datos de consumo pendientes de sincronización',
      cantidad: null,
      unidad: null,
      responsable: 'Sin registro',
      fecha: timestamp,
      simulated: true,
    },
  ],
  historial: [
    {
      id: 'demo-evento-1',
      tipoEvento: 'SIN_DATOS',
      descripcion: 'El historial estará disponible cuando el endpoint de producción sea publicado.',
      estadoAnterior: null,
      estadoNuevo: null,
      responsable: 'Sin registro',
      fecha: timestamp,
      motivo: null,
      simulated: true,
    },
  ],
  costos: {
    materiales: [
      {
        id: 'demo-costo-1',
        insumo: 'Costos históricos pendientes de sincronización',
        cantidad: null,
        unidad: null,
        costoUnitario: null,
        subtotal: null,
        simulated: true,
      },
    ],
    total: null,
    simulated: true,
  },
};
