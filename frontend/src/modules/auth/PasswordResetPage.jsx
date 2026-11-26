import { useEffect, useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { ArrowLeft, ArrowRight } from 'lucide-react';
import { AuthLayout } from './AuthLayout';
import { PasswordField } from './PasswordField';
import { recoveryApi } from './recoveryService';
import { useAuth } from './AuthProvider';
import { Button } from '../../shared/ui/Button';
import { Alert } from '../../shared/ui/Feedback';

/**
 * Valida el enlace recibido por correo, retira su token de la barra de dirección y presenta el cambio de contraseña.
 *
 * @returns {JSX.Element} Formulario de cambio o aviso de enlace inválido.
 * @author Grupo 07
 */
export default function PasswordResetPage() {
  const location = useLocation(), navigate = useNavigate();
  const { logout } = useAuth();
  const [token] = useState(() => new URLSearchParams(location.hash.slice(1)).get('token') || '');
  const [checking, setChecking] = useState(true), [valid, setValid] = useState(false);
  const [busy, setBusy] = useState(false), [error, setError] = useState('');

  useEffect(() => {
    let active = true;
    // El enlace se retira de la barra y no se envía como query al servidor web.
    window.history.replaceState(window.history.state, '', window.location.pathname + window.location.search);
    if (!token) {
      setError('El enlace está incompleto. Solicite uno nuevo.'); setChecking(false);
      return () => { active = false; };
    }
    recoveryApi.validate(token).then(() => { if (active) setValid(true); })
      .catch(failure => { if (active) setError(failure.message); })
      .finally(() => { if (active) setChecking(false); });
    return () => { active = false; };
  }, [token]);

/**
 * Comprueba la confirmación, restablece la contraseña y vuelve al login eliminando la sesión local anterior.
 *
 * @param {Event} event Evento de envío del formulario.
 * @returns {Promise<void>} Actualiza la contraseña o muestra el error de la API.
 * @author Grupo 07
 */
  async function submit(event) {
    event.preventDefault(); setError('');
    const values = Object.fromEntries(new FormData(event.currentTarget));
    if (values.password !== values.confirmation) { setError('Las contraseñas no coinciden.'); return; }
    setBusy(true);
    try {
      await recoveryApi.reset({ token, password: values.password });
      logout();
      navigate('/login', { replace: true, state: { passwordReset: true } });
    } catch (failure) { setError(failure.message); }
    finally { setBusy(false); }
  }

  return <AuthLayout>
    <p className="eyebrow">RECUPERA TU ACCESO</p>
    <h2>Cambiar contraseña</h2>
    <p className="subtle">Complete el siguiente formulario para actualizar su contraseña.</p>
    {checking ? <p className="subtle" role="status">Comprobando enlace…</p> : valid ? <form onSubmit={submit}>
      <fieldset disabled={busy} className="form-fields">
        <PasswordField label="Nueva contraseña" name="password" autoComplete="new-password"
          minLength={8} maxLength={72} hint="Utilice al menos 8 caracteres." required />
        <PasswordField label="Confirma tu nueva contraseña" name="confirmation" autoComplete="new-password"
          minLength={8} maxLength={72} required />
      </fieldset><Alert>{error}</Alert>
      <Button type="submit" className="full-width" icon={ArrowRight} busy={busy}>Restaurar contraseña</Button>
    </form> : <><Alert>{error}</Alert>
      <Link className="button primary full-width" to="/recuperar-acceso">Solicitar nuevo enlace</Link></>}
    <p className="auth-switch"><Link to="/login"><ArrowLeft size={15} /> Volver al inicio de sesión</Link></p>
  </AuthLayout>;
}
