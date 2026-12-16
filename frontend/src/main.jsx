import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import './styles/sistema-pyp.css';
import App from './App.jsx';

/**
 * Punto de entrada principal del front-end React de Sistema PyP.
 * Monta el componente raíz <App /> dentro del contenedor #root en index.html.
 */
createRoot(document.getElementById('root')).render(
  <StrictMode>
    <App />
  </StrictMode>
);
