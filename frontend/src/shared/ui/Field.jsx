import { useId } from 'react';

const examples = {
  nombreCompleto: 'Juan Pérez', email: 'juan@correo.com', nombre: 'Filamento PLA blanco',
  titulo: 'Carcasa para sensor', modelo: 'Creality Ender 3',
  descripcion: 'Impresora del área de prototipado', stockActual: '500',
  stockMinimo: '100', capacidadMaxima: '1000', cantidad: '50',
  motivo: 'Reposición por compra', resultadoRevision: 'Modelo revisado sin errores de geometría.',
  causaFallo: 'Atasco del filamento durante la impresión.',
};

/**
 * Renderiza campos reutilizables y coloca ejemplos debajo, omitiéndolos en contraseñas y archivos.
 *
 * @param {Object} props Etiqueta, tipo, ejemplo, ayuda y propiedades del control.
 * @returns {JSX.Element} Control asociado a una etiqueta y descripciones accesibles.
 * @author Grupo 07
 */
export function Field({ label, options, multiline, hint, example, placeholder, className = '', ...props }) {
  const id = useId();
  const sensitive = props.type === 'password' || /password|confirmation/i.test(props.name || '');
  const sample = !sensitive && !options && props.type !== 'file'
    ? example ?? placeholder?.replace(/^Ej\.?\s*/i, '') ?? examples[props.name] : null;
  const describedBy = [sample && id + '-example', hint && id + '-hint'].filter(Boolean).join(' ') || undefined;
  const shared = { id, 'aria-describedby': describedBy, ...props };
  return <div className={`field ${className}`}>
    <label htmlFor={id}>{label}{props.required && <span aria-hidden="true"> *</span>}</label>
    {options ? <select {...shared}>{options.map(option => <option key={option.value} value={option.value}>{option.label}</option>)}</select>
      : multiline ? <textarea rows={3} {...shared} /> : <input {...shared} />}
    {sample && <small id={id + '-example'} className="field-example">Ejemplo: {sample}</small>}
    {hint && <small id={id + '-hint'}>{hint}</small>}
  </div>;
}
