import { Dialog } from '../../shared/ui/Dialog';
import { StatusBadge } from '../../shared/ui/StatusBadge';
import { Button } from '../../shared/ui/Button';
import { date, jobCode } from '../../shared/format';

export function JobDetails({ job, onClose }) {
  const details = [
    ['Cliente', job.nombreCliente],
    ['Operador', job.nombreOperador || 'Sin asignar'],
    ['Impresora', job.nombreImpresora || 'Sin asignar'],
    ['Archivo', job.nombreArchivo || 'Sin archivo asociado'],
    ['Solicitud', date(job.fechaCreacion)],
    ['Inicio de producción', date(job.fechaHoraInicio)],
    ['Fin de producción', date(job.fechaHoraFin)],
  ];

  return <Dialog title={job.titulo} description={jobCode(job.id)} className="job-detail-dialog" onClose={onClose}>
    <StatusBadge value={job.estado} />
    <dl className="detail-list">{details.map(([label, value]) => <div key={label}><dt>{label}</dt><dd>{value}</dd></div>)}</dl>
    {job.causaFallo && <div className="review-note"><strong>Último motivo de pausa o fallo</strong><p>{job.causaFallo}</p></div>}
    <div className="dialog-actions"><Button onClick={onClose}>Cerrar detalle</Button></div>
  </Dialog>;
}
