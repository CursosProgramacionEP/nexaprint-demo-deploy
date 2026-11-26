import { FormDialog } from '../../shared/ui/FormDialog';
import { Field } from '../../shared/ui/Field';
import { categories, units, options } from '../../shared/catalogs';
import { inventoryApi, supplyPayload } from './inventoryService';

/**
 * Crea o edita un insumo manteniendo las cantidades en una misma unidad y validando sus límites.
 *
 * @param {Object} props Insumo opcional y funciones de cierre y confirmación.
 * @returns {JSX.Element} Formulario de datos y cantidades del insumo.
 * @author Grupo 07
 */
export function SupplyForm({ item, onClose, onSaved }) {
  return <FormDialog title={item ? 'Editar insumo' : 'Nuevo insumo'} onClose={onClose}
    description="Define las cantidades en la misma unidad de medida."
    onSubmit={async values => { await inventoryApi.save(supplyPayload(values), item?.id); onSaved('Insumo guardado.'); }}>
    <Field name="nombre" label="Nombre del insumo" defaultValue={item?.nombre || ''} placeholder="Ej. Filamento PLA blanco" maxLength={200} required />
    <div className="form-grid"><Field name="categoria" label="Categoría" options={options(categories)} defaultValue={item?.categoria || 'FILAMENTO'} required />
      <Field name="unidadMedida" label="Unidad de medida" options={options(units)} defaultValue={item?.unidadMedida || 'GRAMOS'} required /></div>
    <div className="form-grid"><Field name="stockActual" label="Stock actual" type="number" min="0" step="any" defaultValue={item?.stockActual ?? ''} required />
      <Field name="stockMinimo" label="Stock mínimo" type="number" min="0" step="any" defaultValue={item?.stockMinimo ?? ''} required /></div>
    <Field name="capacidadMaxima" label="Capacidad máxima" type="number" min="0" step="any" defaultValue={item?.capacidadMaxima ?? ''} required />
    {item && <p className="form-note">Un cambio del stock quedará registrado como ajuste administrativo. Para una entrada o salida con motivo, utiliza «Movimiento».</p>}
    <Field name="costoUnitario" label="Costo por unidad de medida (S/)" type="number" min="0" step="0.0001" defaultValue={item?.costoUnitario ?? ''} />
    <p className="form-note">Por gramo, mililitro o unidad, según el insumo. Déjalo vacío si aún no conoces el costo.</p>
  </FormDialog>;
}

