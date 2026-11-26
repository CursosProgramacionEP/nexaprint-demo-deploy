import { Box, UserRound, Printer, ArrowUpRight, Activity, PackagePlus, Play, Pause, Check, Trash2 } from 'lucide-react';
import { Button } from '../../shared/ui/Button';
import { StatusBadge } from '../../shared/ui/StatusBadge';
import { canManage, canOperateJob, nextJobStates } from '../../shared/permissions';
import { canRecordConsumption } from './consumptionService';
import { jobCode, date } from '../../shared/format';
const actions = { EN_PROCESO: ['Iniciar', Play], PAUSADO: ['Pausar', Pause], TERMINADO: ['Finalizar', Check] };
export function JobCard({ job, user, onAction }) {
  return <article className="job-card">
    <div className="job-top"><span className="job-code"><Box size={16} />{jobCode(job.id)}</span><StatusBadge value={job.estado} /></div>
    <div className="job-title-row"><div><h3>{job.titulo}</h3><p className="subtle">{job.nombreCliente}</p></div>
      <Button variant="secondary" icon={ArrowUpRight} onClick={() => onAction('detail')}>Detalle</Button>
    </div>
    <div className="job-assignment"><span><UserRound size={15} />{job.nombreOperador || 'Operador sin asignar'}</span><span><Printer size={15} />{job.nombreImpresora || 'Impresora sin asignar'}</span></div>
    <div className="job-metadata"><small className="subtle">Creado: {date(job.fechaCreacion)}</small></div>
    {((canManage(user) && job.estado !== 'TERMINADO') || canRecordConsumption(user, job)) && <div className="job-management-actions">
      {canManage(user) && job.estado !== 'TERMINADO' && <><button onClick={() => onAction('operator')}><UserRound size={14} />Asignar operador</button>
        {job.estado !== 'EN_PROCESO' && <button onClick={() => onAction('printer')}><Printer size={14} />Asignar impresora</button>}</>}
      {canRecordConsumption(user, job) && <button onClick={() => onAction('consumption')}><PackagePlus size={14} />Registrar consumo</button>}
    </div>}
    <div className="job-actions">
      <div className="job-primary-actions">
        {canOperateJob(user, job) && nextJobStates(job).map(state => {
          const [label, icon] = actions[state];
          return <Button key={state} variant={state === 'PAUSADO' ? 'ghost' : 'primary'} icon={icon} onClick={() => onAction('state', state)}>{state === 'EN_PROCESO' && job.estado === 'PAUSADO' ? 'Reanudar' : label}</Button>;
        })}
      </div>
      <div className="job-secondary-actions">
        <Button variant="ghost" icon={Activity} onClick={() => onAction('traceability')}>Trazabilidad</Button>
        {canManage(user) && <Button variant="ghost danger-text" icon={Trash2} aria-label={'Eliminar ' + job.titulo} onClick={() => onAction('delete')} />}
      </div>
    </div>
  </article>;
}
