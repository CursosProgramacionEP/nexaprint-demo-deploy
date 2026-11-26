import { Link } from 'react-router-dom';
import { Box, ArrowLeftRight, Pencil, Trash2, History } from 'lucide-react';
import { Button } from '../../shared/ui/Button';
import { StatusBadge } from '../../shared/ui/StatusBadge';
import { categories, units } from '../../shared/catalogs';
import { number } from '../../shared/format';
export function SupplyCard({ item, admin, onEdit, onMove, onDelete }) {
  const low = item.stockActual <= item.stockMinimo;
  return <article className="supply-card">
    <div className="card-heading"><span className={`item-icon ${low ? 'amber' : 'cyan'}`}><Box size={23} /></span><StatusBadge value={item.estado} /></div>
    <small className="eyebrow">{categories[item.categoria]}</small><h3>{item.nombre}</h3>
    <div className="stock-number"><strong>{number(item.stockActual)}</strong><span>{units[item.unidadMedida]}</span></div>
    <progress className={low ? 'low' : ''} value={item.stockActual} max={item.capacidadMaxima || 1} aria-label={`Stock de ${item.nombre}`} />
    <div className="stock-labels"><span>Mínimo: {number(item.stockMinimo)}</span><span>Capacidad: {number(item.capacidadMaxima)}</span></div>
    <div className="card-actions"><Button variant="secondary" icon={ArrowLeftRight} onClick={onMove}>Movimiento</Button>
      <Link className="button ghost" to={`/movimientos?insumo=${item.id}`} title="Ver historial" aria-label={`Historial de ${item.nombre}`}><History size={17} /></Link>
      {admin && <><Button variant="ghost" icon={Pencil} aria-label={`Editar ${item.nombre}`} onClick={onEdit} />
        <Button variant="ghost danger-text" icon={Trash2} aria-label={`Eliminar ${item.nombre}`} onClick={onDelete} /></>}</div>
  </article>;
}

