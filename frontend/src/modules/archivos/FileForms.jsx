import { useState } from 'react';
import { UploadCloud } from 'lucide-react';
import { FormDialog } from '../../shared/ui/FormDialog';
import { Field } from '../../shared/ui/Field';
import { fileTypes, options, reviewStates } from '../../shared/catalogs';
import { filesApi, extensions } from './fileService';

/**
 * Recibe un modelo o código y lo envía como multipart después de validar formato y tamaño.
 *
 * @param {Object} props Funciones de cierre y confirmación.
 * @returns {JSX.Element} Formulario de carga de archivos.
 * @author Grupo 07
 */
export function UploadForm({ onClose, onSaved }) {
  const [type, setType] = useState('MODELO_3D');
  return <FormDialog title="Subir archivo" description="Comparte un modelo 3D o código para su revisión técnica." onClose={onClose} submitLabel="Subir archivo"
    onSubmit={async values => { await filesApi.upload(values); onSaved('Archivo cargado. Ya está disponible para revisión.'); }}>
    <Field name="tipo" label="Tipo de archivo" options={options(fileTypes)} value={type} onChange={event => setType(event.target.value)} required />
    <div className="upload-zone"><UploadCloud size={36} /><h3>Tu próximo proyecto comienza aquí</h3><p>Hasta 5 MB por archivo</p>
      <Field key={type} name="archivo" label="Seleccionar archivo" type="file" accept={extensions[type].map(value => `.${value}`).join(',')} required
        hint={`Formatos: ${extensions[type].join(', ').toUpperCase()}`} /></div>
  </FormDialog>;
}
/**
 * Registra una revisión técnica y exige observaciones cuando el resultado comunica un problema.
 *
 * @param {Object} props Archivo actual y funciones de cierre y confirmación.
 * @returns {JSX.Element} Formulario de revisión manual del archivo.
 * @author Grupo 07
 */
export function ReviewForm({ item, onClose, onSaved }) {
  return <FormDialog title="Revisión técnica" description={item.nombreArchivo} onClose={onClose} submitLabel="Guardar revisión"
    onSubmit={async values => {
      if (['CON_OBSERVACIONES', 'CRITICO'].includes(values.estadoRevision) && !values.resultadoRevision.trim())
        throw new Error('Describe los ajustes u observaciones para que el cliente pueda revisarlos.');
      await filesApi.review(item.id, values); onSaved('Revisión técnica actualizada.');
    }}>
    <Field name="estadoRevision" label="Resultado" options={options(reviewStates)} defaultValue={item.estadoRevision} required />
    <Field name="resultadoRevision" label="Observaciones técnicas" multiline maxLength={4000} defaultValue={item.resultadoRevision || ''} example="Modelo revisado sin errores de geometría." />
    <p className="form-note">Descarga y revisa el archivo antes de registrar tu evaluación.</p>
  </FormDialog>;
}

