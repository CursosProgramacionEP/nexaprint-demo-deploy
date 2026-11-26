import { useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { Plus, Layers, Play, CheckCircle2, PauseCircle } from 'lucide-react';
import { useAuth } from '../auth/AuthProvider';
import { jobsApi } from './productionService';
import { canRequestJob } from '../../shared/permissions';
import { useNotice, useResource } from '../../shared/useResource';
import { includesText, jobCode } from '../../shared/format';
import { jobStates } from '../../shared/catalogs';
import { PageHeader, StatCard } from '../../shared/ui/PageHeader';
import { Button } from '../../shared/ui/Button';
import { SearchField } from '../../shared/ui/SearchField';
import { Alert, EmptyState, ResourceState } from '../../shared/ui/Feedback';
import { ConfirmDialog } from '../../shared/ui/FormDialog';
import { JobCard } from './JobCard';
import { NewJobForm } from './NewJobForm';
import { AssignmentForm, JobStateForm } from './JobActionForm';
import { JobDetails } from './JobDetails';
import { JobTraceability } from './JobTraceability';
import { ConsumptionForm } from './JobConsumptions';
import { Dialog } from '../../shared/ui/Dialog';
export default function ProductionPage() {
  const { user } = useAuth(), resource = useResource(jobsApi.list);
  const [params, setParams] = useSearchParams();
  const [query, setQuery] = useState(''), [state, setState] = useState('');
  const [dialog, setDialog] = useState(() => params.get('nuevo') === '1' && canRequestJob(user) ? { type: 'new' } : null);
  const [notice, notify] = useNotice(), items = resource.data || [];
  const filtered = items.filter(item => (!state || item.estado === state) && includesText(query, item.titulo, item.nombreCliente, jobCode(item.id))).sort((a, b) => b.id - a.id);
  const saved = message => { notify(message); resource.reload(); };
  const close = () => { setDialog(null); if (params.has('nuevo')) setParams({}); };
  return <><PageHeader title={user.rol === 'ADMIN' ? 'Cola de producción' : 'Mis trabajos'} description="Cada proyecto, su responsable y el siguiente paso.">
    {canRequestJob(user) && <Button icon={Plus} onClick={() => setDialog({ type: 'new' })}>Nueva solicitud</Button>}</PageHeader>
    <Alert success>{notice}</Alert><ResourceState resource={resource}>
      <div className="stats-grid">{[['PENDIENTE', Layers, 'amber'], ['EN_PROCESO', Play, 'cyan'], ['PAUSADO', PauseCircle, 'purple'], ['TERMINADO', CheckCircle2, 'green']].map(([value, Icon, tone]) =>
        <StatCard key={value} label={jobStates[value]} value={items.filter(item => item.estado === value).length} detail="Trabajos" icon={Icon} tone={tone} />)}</div>
      <div className="toolbar"><SearchField value={query} onChange={setQuery} placeholder="Buscar por trabajo, cliente o código…" /></div>
      <div className="tabs" aria-label="Filtrar trabajos por estado">{[['', 'Todos'], ...Object.entries(jobStates)].map(([value, label]) =>
        <button key={value} aria-pressed={state === value} className={state === value ? 'selected' : ''} onClick={() => setState(value)}>{label}<span>{items.filter(item => !value || item.estado === value).length}</span></button>)}</div>
      {filtered.length ? <div className="job-grid">{filtered.map(job => <JobCard key={job.id} job={job} user={user} onAction={(type, target) => setDialog({ type, target, job })} />)}</div>
        : <EmptyState title="El próximo proyecto empieza aquí" description={items.length ? 'No hay trabajos que coincidan con estos filtros.' : user.rol === 'OPERADOR' ? 'Los trabajos aparecerán cuando el administrador te los asigne.' : 'Crea una solicitud para comenzar.'} />}
    </ResourceState>
    {dialog?.type === 'new' && canRequestJob(user) && <NewJobForm onClose={close} onSaved={saved} />}
    {['operator', 'printer'].includes(dialog?.type) && <AssignmentForm job={dialog.job} kind={dialog.type} onClose={close} onSaved={saved} />}
    {dialog?.type === 'state' && <JobStateForm job={dialog.job} target={dialog.target} onClose={close} onSaved={saved} />}
    {dialog?.type === 'detail' && <JobDetails job={dialog.job} onClose={close} />}
    {dialog?.type === 'traceability' && <JobTraceability job={dialog.job} onClose={close} />}
    {dialog?.type === 'consumption' && <Dialog title="Registrar consumo" description={`${jobCode(dialog.job.id)} · ${dialog.job.titulo}`} onClose={close}>
      <ConsumptionForm job={dialog.job} onSaved={() => { saved('Consumo registrado y stock actualizado.'); close(); }} onClose={close} />
    </Dialog>}
    {dialog?.type === 'delete' && <ConfirmDialog title="Eliminar trabajo" onClose={close} onConfirm={async () => { await jobsApi.remove(dialog.job.id); saved('Trabajo eliminado.'); }}>
      Se eliminará «{dialog.job.titulo}». Esta acción no se puede deshacer.</ConfirmDialog>}
  </>;
}
