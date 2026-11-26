import { useState } from 'react';
import { Link, Navigate, useLocation } from 'react-router-dom';
import { ArrowRight } from 'lucide-react';
import { useAuth } from './AuthProvider';
import { AuthLayout } from './AuthLayout';
import { PasswordField } from './PasswordField';
import { Button } from '../../shared/ui/Button';
import { Field } from '../../shared/ui/Field';
import { Alert } from '../../shared/ui/Feedback';

export default function AuthPage({ register = false }) {
  const { user, authenticate } = useAuth();
  const location = useLocation();
  const [credentials, setCredentials] = useState({ email: '', password: '' });
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  if (user) return <Navigate to={location.state?.from?.pathname || '/dashboard'} replace />;

/**
 * Valida la confirmación del registro y envía las credenciales; los errores se muestran sin abandonar el formulario.
 *
 * @param {Event} event Evento de envío del formulario.
 * @returns {Promise<void>} Finaliza la autenticación o presenta el error.
 * @author Grupo 07
 */
  async function submit(event) {
    event.preventDefault(); setError('');
    const values = Object.fromEntries(new FormData(event.currentTarget));
    if (register && values.password !== values.confirmation) { setError('Las contraseñas no coinciden.'); return; }
    setBusy(true);
    try {
      await authenticate({ email: credentials.email.trim(), password: credentials.password,
        ...(register ? { nombreCompleto: values.nombreCompleto.trim() } : {}) }, register);
    } catch (failure) { setError(failure.message); }
    finally { setBusy(false); }
  }

  return <AuthLayout>
    <p className="eyebrow">BIENVENIDO A NEXAPRINT</p>
    <h2>{register ? 'Crea tu cuenta' : 'Lleva tus proyectos al siguiente nivel.'}</h2>
    <p className="subtle">{register ? 'Regístrate como cliente para enviar tus archivos y solicitar trabajos.' : 'Inicia sesión para continuar con tus proyectos.'}</p>
    {!register && location.state?.passwordReset && <Alert success>Su contraseña se actualizó correctamente. Inicie sesión con su nueva contraseña.</Alert>}
    <form onSubmit={submit}>
      <fieldset disabled={busy} className="form-fields">
        {register && <Field label="Nombre completo" name="nombreCompleto" autoComplete="name" maxLength={150} required />}
        <Field label="Correo electrónico" name="email" type="email" autoComplete="email" required
          value={credentials.email} onChange={event => setCredentials({ ...credentials, email: event.target.value })} />
        <PasswordField label="Contraseña" name="password"
          minLength={register ? 8 : undefined} maxLength={72}
          autoComplete={register ? 'new-password' : 'current-password'} required
          hint={register ? 'Utiliza al menos 8 caracteres.' : undefined}
          value={credentials.password} onChange={event => setCredentials({ ...credentials, password: event.target.value })} />
        {register && <PasswordField label="Repite la contraseña" name="confirmation" autoComplete="new-password" required />}
      </fieldset>
      {!register && <div className="forgot-link"><Link to="/recuperar-acceso">¿Olvidaste tu contraseña?</Link></div>}
      <Alert>{error}</Alert>
      <Button type="submit" className="full-width" icon={ArrowRight} busy={busy}>{register ? 'Crear cuenta' : 'Iniciar sesión'}</Button>
    </form>
    <p className="auth-switch">{register ? '¿Ya tienes una cuenta?' : '¿Es tu primera visita?'} <Link to={register ? '/login' : '/register'}>{register ? 'Inicia sesión' : 'Crear una cuenta'}</Link></p>
  </AuthLayout>;
}
