import { useEffect, useId, useRef } from 'react';
import { X } from 'lucide-react';
import { Button } from './Button';
/**
 * Abre un diálogo nativo y devuelve el foco al botón de origen sin desplazar la página.
 *
 * @param {Object} props Título, descripción, contenido, cierre y estado de guardado.
 * @returns {JSX.Element} Diálogo modal accesible.
 * @author Grupo 07
 */
export function Dialog({ title, description, children, onClose, busy = false, className = '' }) {
  const ref = useRef(null), titleId = useId();
  useEffect(() => {
    const node = ref.current, trigger = document.activeElement;
    node.showModal();
    return () => {
      node.close();
      if (trigger?.isConnected) trigger.focus({ preventScroll: true });
    };
  }, []);
  return <dialog ref={ref} className={`dialog ${className}`.trim()} aria-labelledby={titleId} onCancel={event => { event.preventDefault(); if (!busy) onClose(); }}>
    <div className="dialog-heading"><div><p className="eyebrow">NEXAPRINT</p><h2 id={titleId}>{title}</h2></div>
      <Button variant="ghost" icon={X} aria-label="Cerrar ventana" disabled={busy} onClick={onClose} /></div>
    {description && <p className="dialog-description">{description}</p>}{children}
  </dialog>;
}
