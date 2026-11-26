import { useState } from 'react';
import { Eye, EyeOff } from 'lucide-react';
import { Field } from '../../shared/ui/Field';

/**
 * Alterna la visibilidad de una contraseña sin mostrar ejemplos ni completar el valor del campo.
 *
 * @param {Object} props Etiqueta, nombre y restricciones del campo.
 * @returns {JSX.Element} Campo con botón accesible para mostrar u ocultar la contraseña.
 * @author Grupo 07
 */
export function PasswordField({ label, ...props }) {
  const [visible, setVisible] = useState(false);
  return <div className="password-field">
    <Field label={label} {...props} type={visible ? 'text' : 'password'} />
    <button type="button" className="password-toggle"
      aria-label={(visible ? 'Ocultar ' : 'Mostrar ') + label.toLowerCase()}
      onClick={() => setVisible(value => !value)}>
      {visible ? <EyeOff size={18} /> : <Eye size={18} />}
    </button>
  </div>;
}
