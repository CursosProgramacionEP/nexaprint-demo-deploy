import { useCallback, useEffect, useRef, useState } from 'react';

// Cancelar consultas anteriores impide que sobrescriban datos más recientes.
/**
 * Carga un recurso y conserva la lista al recargar, cancelando las peticiones que ya no se necesitan.
 *
 * @param {function(AbortSignal): Promise<*>} loader Consulta que respeta la señal de cancelación.
 * @returns {Object} Datos, estado de carga, error y función reload.
 * @author Grupo 07
 */
export function useResource(loader) {
  const [state, setState] = useState({ data: null, loading: true, error: null });
  const previousLoader = useRef(null);
  const [revision, setRevision] = useState(0);
  const reload = useCallback(() => setRevision(value => value + 1), []);
  useEffect(() => {
    const controller = new AbortController();
    const sameResource = previousLoader.current === loader;
    previousLoader.current = loader;
    setState(current => ({ data: sameResource ? current.data : null, loading: true, error: null }));
    loader(controller.signal).then(
      data => { if (!controller.signal.aborted) setState({ data, loading: false, error: null }); },
      error => { if (!controller.signal.aborted) setState(current => ({ ...current, loading: false, error })); },
    );
    return () => controller.abort();
  }, [loader, revision]);
  return { ...state, reload };
}

/**
 * Muestra una confirmación temporal y elimina el temporizador al desmontar el componente.
 *
 * @returns {Array} Mensaje actual y función para notificar durante seis segundos.
 * @author Grupo 07
 */
export function useNotice() {
  const [notice, setNotice] = useState('');
  const timeout = useRef();
  useEffect(() => () => clearTimeout(timeout.current), []);
  const notify = useCallback(message => {
    clearTimeout(timeout.current);
    setNotice(message);
    timeout.current = setTimeout(() => setNotice(''), 6000);
  }, []);
  return [notice, notify];
}

