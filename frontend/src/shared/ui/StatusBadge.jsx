import { jobStates, printerStates, reviewStates, stockStates } from '../catalogs';
const tones = { EN_PROCESO: 'cyan', APROBADO: 'green', TERMINADO: 'green', DISPONIBLE: 'green', OCUPADA: 'cyan',
  PENDIENTE: 'amber', PAUSADO: 'amber', STOCK_BAJO: 'amber', CON_OBSERVACIONES: 'amber',
  MANTENIMIENTO: 'purple', CRITICO: 'rose', SIN_STOCK: 'rose' };
export function StatusBadge({ value, label }) {
  return <span className={`badge ${tones[value] || 'muted'}`}><i aria-hidden="true" />{label || ({ ...jobStates, ...printerStates, ...reviewStates, ...stockStates }[value]) || value}</span>;
}

