import { Box, FileCode2, Download, ClipboardCheck, Trash2 } from 'lucide-react';
import { Button } from '../../shared/ui/Button';
import { StatusBadge } from '../../shared/ui/StatusBadge';
import { date } from '../../shared/format';
import { canDeleteFile, isStaff } from '../../shared/permissions';
export function FileCard({ item, user, downloading, onDownload, onReview, onDelete }) {
  const Icon = item.tipoArchivo === 'MODELO_3D' ? Box : FileCode2;
  return <article className="file-card"><div className="file-visual"><Icon size={42} strokeWidth={1.2} /><span>{item.tipoArchivo === 'MODELO_3D' ? 'MODELO 3D' : 'CÓDIGO FUENTE'}</span></div>
    <div className="file-content"><StatusBadge value={item.estadoRevision} /><h3 title={item.nombreArchivo}>{item.nombreArchivo}</h3>
      <p className="subtle">{item.nombreUsuario}</p><small className="subtle">{date(item.fechaCarga)}</small>
      {item.resultadoRevision && <div className="review-note"><strong>Revisión técnica</strong><p>{item.resultadoRevision}</p></div>}
      <div className="card-actions"><Button variant="secondary" icon={Download} busy={downloading} onClick={onDownload}>Descargar</Button>
        {isStaff(user) && <Button variant="ghost" icon={ClipboardCheck} aria-label={`Revisar ${item.nombreArchivo}`} onClick={onReview} />}
        {canDeleteFile(user, item) && <Button variant="ghost danger-text" icon={Trash2} aria-label={`Eliminar ${item.nombreArchivo}`} onClick={onDelete} />}</div>
    </div></article>;
}

