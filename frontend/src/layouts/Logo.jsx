import { Link } from 'react-router-dom';

export function Logo({ compact = false }) {
  return (
    <Link className="brand" to="/dashboard" aria-label="NexaPrint, inicio">
      <img src="/nexa-logo.svg" alt="" width="44" height="44" />
      {!compact && <span>Nexa<span className="accent">Print</span>
        <small>TALLER 3D Y ELECTRÓNICA</small>
      </span>}
    </Link>
  );
}
