import { Sun, Moon } from 'lucide-react';
import { useTheme } from '../../shared/ThemeProvider';
import { Button } from '../../shared/ui/Button';
import { Logo } from '../../layouts/Logo';

export function AuthLayout({ children }) {
  const { theme, toggleTheme } = useTheme();
  return <main className="auth-shell">
    <section className="auth-story">
      <Logo />
      <div className="auth-intro">
        <h1>De la idea<br />a la <span>impresión.</span></h1>
        <p>El espacio donde tu taller se organiza.<br />Conecta tus materiales, archivos y producción.</p>
        <div className="printer-illustration" aria-hidden="true">
          <div className="printer-frame"><div className="printer-rail" /><div className="printer-nozzle" />
            <div className="printed-object"><i /><i /><i /><i /><i /><i /></div><div className="printer-bed" />
          </div>
        </div>
      </div>
    </section>
    <section className="auth-panel">
      <Button variant="ghost" className="auth-theme" icon={theme === 'dark' ? Sun : Moon}
        aria-label="Cambiar tema" onClick={toggleTheme} />
      <div className="auth-form"><div className="auth-mobile-logo"><Logo /></div>{children}</div>
    </section>
  </main>;
}
