import { Component } from 'react';
export class ErrorBoundary extends Component {
  state = { failed: false };
  static getDerivedStateFromError() { return { failed: true }; }
  render() {
    if (this.state.failed) return <main className="state-block"><h1>No pudimos mostrar esta pantalla</h1>
      <p>Recarga la aplicación para volver a intentarlo.</p><button className="button primary" onClick={() => window.location.reload()}>Recargar</button></main>;
    return this.props.children;
  }
}

