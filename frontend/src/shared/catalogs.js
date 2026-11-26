export const roles = { ADMIN: 'Administrador', OPERADOR: 'Operador', CLIENTE: 'Cliente' };
export const categories = { RESINA: 'Resina', FILAMENTO: 'Filamento', PLACA: 'Placa de desarrollo', COMPONENTE: 'Componente electrónico' };
export const units = { GRAMOS: 'g', MILILITROS: 'ml', UNIDAD: 'ud.', METROS: 'm' };
export const jobStates = { PENDIENTE: 'Pendiente', EN_PROCESO: 'En proceso', PAUSADO: 'Pausado', TERMINADO: 'Terminado' };
export const printerStates = { DISPONIBLE: 'Disponible', OCUPADA: 'Ocupada', MANTENIMIENTO: 'Mantenimiento' };
export const reviewStates = { PENDIENTE: 'Pendiente', APROBADO: 'Aprobado', CON_OBSERVACIONES: 'Con observaciones', CRITICO: 'Requiere ajustes' };
export const stockStates = { DISPONIBLE: 'Disponible', STOCK_BAJO: 'Stock bajo', SIN_STOCK: 'Sin stock' };
export const fileTypes = { MODELO_3D: 'Modelo 3D', CODIGO: 'Código' };
export const options = catalog => Object.entries(catalog).map(([value, label]) => ({ value, label }));

