import { useCallback, useRef, useState } from 'react';
import { inventoryApi } from '../inventario/inventoryService';
import { consumptionsApi, consumptionPayload } from './consumptionService';
import { useResource } from '../../shared/useResource';
import { units } from '../../shared/catalogs';
import { date } from '../../shared/format';
import { Field } from '../../shared/ui/Field';
import { Button } from '../../shared/ui/Button';
import { Alert, ResourceState } from '../../shared/ui/Feedback';
import '../../styles/consumptions.css';

const quantity = new Intl.NumberFormat('es-PE', { maximumFractionDigits: 4 });

export function JobConsumptions({ job, user }) {
  const loader = useCallback(signal => consumptionsApi.list(job.id, signal), [job.id]);
  const history = useResource(loader);
  return <section aria-label="Consumos del trabajo" className="job-consumptions">
    <div className="section-heading">
      <div><p className="eyebrow">Materiales</p><h3>Consumos del trabajo</h3></div>
      {!history.loading && <span className="section-count">{history.data?.length || 0}</span>}
    </div>
    <details className="consumption-panel">
      <summary><span>Insumos consumidos</span><span className="panel-action">Ver detalle</span></summary>
      <ResourceState resource={history}>
        {history.data?.length ? <ul className="consumption-list">{history.data.map(item => <li key={item.id}>
          <div className="consumption-item-heading"><strong>{item.nombreInsumo}</strong><span>{quantity.format(item.cantidad)} {units[item.unidadMedida]}</span></div>
          <p>{item.motivo}</p><small>{item.nombreUsuario} · {date(item.fecha)}</small>
          <p className="form-note">Costo unitario: {item.costoUnitario == null ? 'No informado' : `S/ ${quantity.format(item.costoUnitario)}`}</p>
        </li>)}</ul> : <p className="consumption-empty">Aún no se ha registrado consumo de materiales.</p>}
      </ResourceState>
    </details>
  </section>;
}

export function ConsumptionForm({ job, onSaved, onClose }) {
  const supplies = useResource(inventoryApi.list);
  const [busy, setBusy] = useState(false), [error, setError] = useState(''), [notice, setNotice] = useState('');
  const submitting = useRef(false);
  async function submit(event) {
    event.preventDefault();
    if (submitting.current) return;
    const form = event.currentTarget;
    const values = Object.fromEntries(new FormData(form));
    submitting.current = true; setBusy(true); setError(''); setNotice('');
    try {
      await consumptionsApi.create(job.id, consumptionPayload(values, supplies.data || []));
      form.reset(); setNotice('Consumo registrado y stock actualizado.'); onSaved(); supplies.reload();
    } catch (failure) {
      setError(failure.message || 'No se pudo registrar el consumo.'); supplies.reload();
    } finally { submitting.current = false; setBusy(false); }
  }
  const options = [{ value: '', label: 'Selecciona un insumo' }, ...(supplies.data || []).filter(item => item.stockActual > 0)
    .map(item => ({ value: item.id, label: `${item.nombre} — ${quantity.format(item.stockActual)} ${units[item.unidadMedida]} disponibles` }))];
  return <ResourceState resource={supplies}><form onSubmit={submit} aria-label="Registrar consumo" className="consumption-form">
    <fieldset className="form-fields" disabled={busy || supplies.loading || !!supplies.error}>
      <Field name="insumoId" label="Insumo" options={options} required />
      <Field name="cantidad" label="Cantidad utilizada" type="number" min="0.0001" step="0.0001" required hint="Usa la unidad de medida del insumo seleccionado." />
      <Field name="motivo" label="Motivo del consumo" maxLength={500} multiline required example="Material utilizado para imprimir la carcasa." />
      <div className="consumption-form-actions">
        <Button type="submit" busy={busy}>Registrar consumo</Button>
        {onClose && <Button type="button" variant="secondary" onClick={onClose}>Cancelar</Button>}
      </div>
    </fieldset><Alert>{error}</Alert><Alert success>{notice}</Alert>
  </form></ResourceState>;
}
