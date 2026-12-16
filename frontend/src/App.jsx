import { useState } from 'react';
import LoginPage from './pages/LoginPage.jsx';
import PacienteDashboardPage from './pages/PacienteDashboardPage.jsx';
import RegisterPage from './pages/RegisterPage.jsx';
import SaludDashboardPage from './pages/SaludDashboardPage.jsx';

const CLAVE_SESION_UI = 'sistemapyp_usuario_resumen';

/**
 * Recupera únicamente el resumen público del usuario (sin contraseña)
 * desde sessionStorage para mantener la vista al recargar durante la sesión.
 */
function cargarUsuarioSesion() {
  try {
    const guardado = sessionStorage.getItem(CLAVE_SESION_UI);
    if (!guardado) {
      return null;
    }
    const parsed = JSON.parse(guardado);
    if (parsed && parsed.idUsuario && parsed.tipoUsuario) {
      return parsed;
    }
    return null;
  } catch {
    return null;
  }
}

/**
 * Componente raíz de Sistema PyP (GA7-220501096-AA4-EV03).
 *
 * Nota académica de arquitectura:
 * Administra la navegación entre pantallas (Login, Registro, Dashboard del
 * Paciente y Panel del Personal de Salud) usando useState sin librerías
 * externas. Esta separación de vistas es únicamente visual para el prototipo
 * local y no sustituye autorización completa en el backend.
 */
function App() {
  const [usuarioActivo, setUsuarioActivo] = useState(cargarUsuarioSesion);
  const [vistaPublica, setVistaPublica] = useState('login');
  const [mensajeLogin, setMensajeLogin] = useState('');

  function manejarLoginExitoso(usuario) {
    // Se conserva únicamente el resumen seguro devuelto por la API (sin contraseña)
    sessionStorage.setItem(CLAVE_SESION_UI, JSON.stringify(usuario));
    setUsuarioActivo(usuario);
    setMensajeLogin('');
  }

  function manejarCerrarSesion() {
    sessionStorage.removeItem(CLAVE_SESION_UI);
    setUsuarioActivo(null);
    setVistaPublica('login');
    setMensajeLogin('Sesión cerrada correctamente.');
  }

  function manejarRegistroExitoso(mensajeConfirmacion) {
    setVistaPublica('login');
    setMensajeLogin(mensajeConfirmacion);
  }

  // Si hay un usuario autenticado, se muestra su panel correspondiente
  if (usuarioActivo) {
    if (usuarioActivo.tipoUsuario === 'PERSONAL_SALUD') {
      return (
        <SaludDashboardPage
          usuario={usuarioActivo}
          onCerrarSesion={manejarCerrarSesion}
        />
      );
    }

    return (
      <PacienteDashboardPage
        usuario={usuarioActivo}
        onCerrarSesion={manejarCerrarSesion}
      />
    );
  }

  // Vistas públicas: Inicio de Sesión y Registro de Pacientes
  if (vistaPublica === 'registro') {
    return (
      <RegisterPage
        onRegistroExitoso={manejarRegistroExitoso}
        onVolverLogin={() => {
          setMensajeLogin('');
          setVistaPublica('login');
        }}
      />
    );
  }

  return (
    <LoginPage
      mensajeInicial={mensajeLogin}
      onLoginExitoso={manejarLoginExitoso}
      onIrARegistro={() => {
        setMensajeLogin('');
        setVistaPublica('registro');
      }}
    />
  );
}

export default App;
