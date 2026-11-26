import { request } from '../../shared/api.js';
export const FILE_LIMIT = 5 * 1024 * 1024;
export const extensions = { MODELO_3D: ['stl', 'obj', '3mf'], CODIGO: ['ino', 'c', 'cpp', 'h', 'hpp', 'py', 'txt'] };
/**
 * Valida que el archivo tenga contenido, no supere 5 MB y use una extensión del tipo seleccionado.
 *
 * @param {File} file Archivo elegido por el usuario.
 * @param {string} type MODELO_3D o CODIGO.
 * @throws {Error} Si el archivo está vacío, es demasiado grande o tiene un formato incompatible.
 * @author Grupo 07
 */
export function validateFile(file, type) {
  if (!file || !file.size) throw new Error('Selecciona un archivo que no esté vacío.');
  if (file.size > FILE_LIMIT) throw new Error('El archivo no puede superar los 5 MB.');
  const extension = file.name.split('.').pop().toLowerCase();
  if (!extensions[type]?.includes(extension)) throw new Error('La extensión del archivo no corresponde al tipo seleccionado.');
}
export const filesApi = {
  list: signal => request('/archivos', { signal }),
  upload: values => {
    validateFile(values.archivo, values.tipo);
    const body = new FormData(); body.append('archivo', values.archivo); body.append('tipo', values.tipo);
    return request('/archivos', { method: 'POST', body });
  },
  review: (id, values) => request(`/archivos/${id}/revision`, { method: 'PUT', body: values }),
  remove: id => request(`/archivos/${id}`, { method: 'DELETE' }),
/**
 * Descarga el archivo autorizado usando el JWT y libera la URL temporal del navegador.
 *
 * @param {Object} item Metadatos del archivo con id y nombreArchivo.
 * @returns {Promise<void>} Inicia la descarga con el nombre original.
 * @throws {ApiError} Si el servidor rechaza la descarga.
 * @author Grupo 07
 */
  download: async item => {
    const blob = await request(`/archivos/${item.id}/descarga`, { binary: true });
    const url = URL.createObjectURL(blob);
    const link = document.createElement('a'); link.href = url; link.download = item.nombreArchivo;
    document.body.append(link); link.click(); link.remove();
    setTimeout(() => URL.revokeObjectURL(url), 1000);
  },
};

