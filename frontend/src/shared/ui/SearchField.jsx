import { useId } from 'react';
import { Search } from 'lucide-react';

/**
 * Presenta la búsqueda vacía con su ejemplo debajo del control.
 *
 * @param {Object} props Valor, función onChange, etiqueta y ejemplo.
 * @returns {JSX.Element} Campo de búsqueda accesible.
 * @author Grupo 07
 */
export function SearchField({ value, onChange, placeholder = 'Buscar…', label, example }) {
  const id = useId();
  const sample = example || (/correo|responsable/.test(placeholder) ? 'Juan Pérez' :
    /insumo|material/.test(placeholder) ? 'Filamento PLA' :
    /archivo/.test(placeholder) ? 'carcasa.stl' : /impresora/.test(placeholder) ? 'Ender 3' : 'Carcasa para sensor');
  return <div className="search-control">
    <label className="search-label" htmlFor={id}>{label || 'Buscar'}</label>
    <div className="search-field"><Search size={17} aria-hidden="true" />
      <input id={id} type="search" aria-label={label || placeholder.replace(/…$/, '')}
        aria-describedby={id + '-example'} value={value}
        onChange={event => onChange(event.target.value)} />
    </div><small id={id + '-example'} className="field-example">Ejemplo: {sample}</small>
  </div>;
}
