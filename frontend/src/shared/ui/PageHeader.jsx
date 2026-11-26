export function PageHeader({ title, children }) {
  return (
    <header className={`page-heading ${children ? 'with-actions' : ''}`}>
      <h1 className="sr-only">{title}</h1>
      {children && <div className="page-actions" aria-label={'Acciones de ' + title}>
        {children}
      </div>}
    </header>
  );
}

export function StatCard({ label, value, detail, icon: Icon, tone = 'cyan' }) {
  return <article className="stat-card">
    <div className="stat-heading"><span>{label}</span>
      <span className={`stat-icon ${tone}`}>{Icon && <Icon size={19} />}</span>
    </div><strong>{value}</strong><small>{detail}</small>
  </article>;
}
