import { useState } from 'react';
import { Upload, FolderOpen, ClipboardCheck, CheckCircle2 } from 'lucide-react';
import { useAuth } from '../auth/AuthProvider';
import { filesApi } from './fileService';
import { useNotice, useResource } from '../../shared/useResource';
import { includesText } from '../../shared/format';
import { options, reviewStates } from '../../shared/catalogs';
import { PageHeader, StatCard } from '../../shared/ui/PageHeader';
import { Button } from '../../shared/ui/Button';
import { Field } from '../../shared/ui/Field';
import { SearchField } from '../../shared/ui/SearchField';
import { Alert, EmptyState, ResourceState } from '../../shared/ui/Feedback';
import { ConfirmDialog } from '../../shared/ui/FormDialog';
import { UploadForm, ReviewForm } from './FileForms';
import { FileCard } from './FileCard';
export default function FilesPage() {
  const { user } = useAuth();
  const resource = useResource(filesApi.list);
  const [query, setQuery] = useState('');
  const [status, setStatus] = useState('');
  const [dialog, setDialog] = useState(null);
  const [downloading, setDownloading] = useState(null);
  const [error, setError] = useState('');
  const [notice, notify] = useNotice();
  const items = resource.data || [];
  const filtered = items.filter(item => (!status || item.estadoRevision === status) && includesText(query, item.nombreArchivo, item.nombreUsuario))
    .sort((left, right) => right.id - left.id);
  const saved = message => { notify(message); resource.reload(); };
  async function download(item) {
    setDownloading(item.id); setError('');
    try { await filesApi.download(item); } catch (failure) { setError(failure.message); }
    finally { setDownloading(null); }
  }
  return <><PageHeader title={user.rol === 'CLIENTE' ? 'Mis archivos' : 'Archivos y revisión'} description="Diseños y código, listos para el siguiente paso.">
    <Button icon={Upload} onClick={() => setDialog({ type: 'upload' })}>Subir archivo</Button></PageHeader>
    <Alert success>{notice}</Alert><Alert>{error}</Alert><ResourceState resource={resource}>
      <div className="stats-grid three"><StatCard label="Archivos" value={items.length} detail="Diseños y código registrados" icon={FolderOpen} />
        <StatCard label="Por revisar" value={items.filter(item => item.estadoRevision === 'PENDIENTE').length} detail="Pendientes de revisión técnica" icon={ClipboardCheck} tone="amber" />
        <StatCard label="Aprobados" value={items.filter(item => item.estadoRevision === 'APROBADO').length} detail="Con revisión completada" icon={CheckCircle2} tone="green" /></div>
      <div className="toolbar"><SearchField value={query} onChange={setQuery} placeholder="Buscar archivo o autor…" />
        <Field label="Revisión" className="compact" value={status} onChange={event => setStatus(event.target.value)}
          options={[{ value: '', label: 'Todos los estados' }, ...options(reviewStates)]} /></div>
      {filtered.length ? <div className="cards-grid">{filtered.map(item => <FileCard key={item.id} item={item} user={user}
        downloading={downloading === item.id} onDownload={() => download(item)} onReview={() => setDialog({ type: 'review', item })}
        onDelete={() => setDialog({ type: 'delete', item })} />)}</div> : <EmptyState title="Un espacio para tus diseños" description={items.length ? 'No hay archivos que coincidan con los filtros.' : 'Sube un modelo 3D o código para comenzar.'} />}
    </ResourceState>
    {dialog?.type === 'upload' && <UploadForm onClose={() => setDialog(null)} onSaved={saved} />}
    {dialog?.type === 'review' && <ReviewForm item={dialog.item} onClose={() => setDialog(null)} onSaved={saved} />}
    {dialog?.type === 'delete' && <ConfirmDialog title="Eliminar archivo" onClose={() => setDialog(null)} onConfirm={async () => {
      await filesApi.remove(dialog.item.id); saved('Archivo eliminado.');
    }}>Se eliminará «{dialog.item.nombreArchivo}». Si está asociado a un trabajo, el servidor conservará el archivo y te informará.</ConfirmDialog>}
  </>;
}

