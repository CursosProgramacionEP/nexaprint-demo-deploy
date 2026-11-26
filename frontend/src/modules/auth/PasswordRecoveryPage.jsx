import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { ArrowLeft, Mail } from 'lucide-react';
import { AuthLayout } from './AuthLayout';
import { recoveryApi } from './recoveryService';
import { Field } from '../../shared/ui/Field';
import { Button } from '../../shared/ui/Button';
import { Alert } from '../../shared/ui/Feedback';

export default function PasswordRecoveryPage() {
  const [email, setEmail] = useState('');
  const [sent, setSent] = useState(false), [busy, setBusy] = useState(false);
  const [error, setError] = useState(''), [seconds, setSeconds] = useState(0);
  useEffect(() => {
    if (!seconds) return;
    const timer = setTimeout(() => setSeconds(value => value - 1), 1000);
    return () => clearTimeout(timer);
  }, [seconds]);

/**
 * Solicita instrucciones por correo y activa el intervalo de espera antes del reenvío.
 *
 * @param {Event} event Evento de envío del formulario de recuperación.
 * @returns {Promise<void>} Confirma la solicitud sin revelar si la cuenta existe.
 * @author Grupo 07
 */
  async function sendLink(event) {
    event.preventDefault(); setError(''); setBusy(true);
    try {
      await recoveryApi.requestLink(email.trim());
      setSent(true); setSeconds(60);
    } catch (failure) { setError(failure.message); }
    finally { setBusy(false); }
  }

  return <AuthLayout>
    <p className="eyebrow">RECUPERA TU ACCESO</p>
    <h2>Ingrese correo electrónico</h2>
    <p className="subtle">Proporcione su dirección de correo electrónico y le enviaremos instrucciones para restablecer su contraseña.</p>
    {sent && <Alert success>Si el correo pertenece a una cuenta activa, recibirá un enlace para actualizar su contraseña. Revise también Spam.</Alert>}
    <form onSubmit={sendLink}>
      <fieldset disabled={busy} className="form-fields">
        <Field label="Correo electrónico" name="email" type="email" autoComplete="email" maxLength={254} required
          value={email} onChange={event => setEmail(event.target.value)} />
      </fieldset><Alert>{error}</Alert>
      <Button type="submit" className="full-width" icon={Mail} busy={busy} disabled={seconds > 0}>
        {seconds ? 'Reenviar en ' + seconds + ' s' : sent ? 'Reenviar instrucciones' : 'Enviar instrucciones'}
      </Button>
    </form>
    <p className="auth-switch"><Link to="/login"><ArrowLeft size={15} /> Volver al inicio de sesión</Link></p>
  </AuthLayout>;
}
