import React from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter } from 'react-router-dom';
import { AuthProvider } from './modules/auth/AuthProvider';
import { ThemeProvider } from './shared/ThemeProvider';
import { ErrorBoundary } from './shared/ui/ErrorBoundary';
import App from './app/App';
import '@fontsource-variable/inter';
import './styles/theme.css';
import './styles/base.css';
import './styles/layout.css';
import './styles/components.css';
import './styles/pages.css';

createRoot(document.getElementById('root')).render(
  <React.StrictMode>
    <ErrorBoundary>
      <BrowserRouter>
        <ThemeProvider><AuthProvider><App /></AuthProvider></ThemeProvider>
      </BrowserRouter>
    </ErrorBoundary>
  </React.StrictMode>,
);

