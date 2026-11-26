import { FormDialog } from '../../shared/ui/FormDialog';
import { Field } from '../../shared/ui/Field';
import { number } from '../../shared/format';
import { units } from '../../shared/catalogs';
import { inventoryApi } from './inventoryService';

/**
 * Convierte una salida en cantidad negativa y exige una cantidad positiva y finita antes de enviarla.
 *
 * @param {Object} props Insumo actual y funciones onClose/onSaved.
 * @returns {JSX.Element} Formulario para registrar un movimiento con motivo.
 * @author Grupo 07
 */
export function MovementForm({ item, onClose, onSaved }) {
  return <FormDialog title="Registrar movimiento" description={`${item.nombre} · Stock actual: ${number(item.stockActual)} ${units[item.unidadMedida]}`}
    onClose={onClose} submitLabel="Registrar movimiento" onSubmit={async values => {
      const quantity = Number(values.cantidad);
      if (!Number.isFinite(quantity) || quantity <= 0) throw new Error('La cantidad debe ser mayor que cero.');
      await inventoryApi.move(item.id, { cantidad: values.tipo === 'SALIDA' ? -quantity : quantity, motivo: values.motivo.trim() });
      onSaved('Movimiento registrado y stock actualizado.');
    }}>
    <div className="form-grid"><Field name="tipo" label="Tipo de movimiento" options={[{ value: 'ENTRADA', label: 'Entrada de material' }, { value: 'SALIDA', label: 'Salida de material' }]} />
      <Field name="cantidad" label={`Cantidad (${units[item.unidadMedida]})`} type="number" min="0.000001" step="any" required /></div>
    <Field name="motivo" label="Motivo" placeholder="Ej. Reposición por compra" multiline maxLength={500} required />
  </FormDialog>;
}

