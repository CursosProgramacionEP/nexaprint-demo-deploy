import { LoaderCircle } from 'lucide-react';
export function Button({ children, icon: Icon, variant = 'primary', busy, className = '', disabled, ...props }) {
  return <button type="button" {...props} disabled={disabled || busy} className={`button ${variant} ${className}`}>
    {busy ? <LoaderCircle size={17} className="spin" aria-hidden="true" /> : Icon && <Icon size={17} aria-hidden="true" />}
    {children}
  </button>;
}

