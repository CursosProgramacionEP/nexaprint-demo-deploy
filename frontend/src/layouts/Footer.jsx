import { useState } from 'react';
import { Phone } from 'lucide-react';
import { Dialog } from '../shared/ui/Dialog';

const titles = { privacy: 'Privacidad y datos', about: 'Acerca de NexaPrint', contact: 'Nuestras oficinas' };

export function Footer() {
  const [open, setOpen] = useState(null);
  return (
    <>
      <footer className="workspace-footer">
        <p>© NexaPrint 2026 <span>El motor inteligente de tu taller 3D</span></p>
        <nav aria-label="Información de NexaPrint">
          <button onClick={() => setOpen('privacy')}>Privacidad y datos</button>
          <button onClick={() => setOpen('about')}>Acerca de</button>
          <button onClick={() => setOpen('contact')}>Contáctanos</button>
        </nav>
      </footer>
      {open && <Dialog title={titles[open]} onClose={() => setOpen(null)}>
        {open === 'privacy' && <div className="footer-information">
          <p>Tu cuenta, archivos y trabajos se guardan en el servidor del taller. El acceso depende del rol asignado a cada usuario.</p>
          <p>Este navegador conserva tus preferencias de apariencia y notificaciones. La sesión se guarda en la pestaña y se elimina al cerrar sesión.</p>
          <p>Para consultar o corregir tus datos, contacta al responsable del taller.</p>
        </div>}
        {open === 'about' && <div className="footer-information">
          <p>NexaPrint organiza la trazabilidad del taller 3D y de electrónica: usuarios, inventario, archivos y producción.</p>
          <p>Este avance comprende los módulos 1 al 4. La revisión de archivos es manual; las funciones de IA se incorporarán en una etapa posterior.</p>
        </div>}
        {open === 'contact' && <div className="footer-information">
          <p>Conversemos sobre tu próximo proyecto. Contacta al equipo de NexaPrint para consultas y atención.</p>
          <a className="contact-card" href="tel:+51968053009">
            <span className="item-icon cyan"><Phone size={24} /></span>
            <span><small>Teléfono de contacto</small><strong>+51 968 053 009</strong></span>
          </a>
          <p>Selecciona el número para llamar.</p>
        </div>}
      </Dialog>}
    </>
  );
}
