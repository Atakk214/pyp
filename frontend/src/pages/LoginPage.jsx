import { useState } from 'react';
import { iniciarSesion } from '../services/authService.js';
import AlertMessage from '../components/AlertMessage.jsx';
import Footer from '../components/Footer.jsx';
import FormField from '../components/FormField.jsx';
import { IconPulse, IconShield } from '../components/Icons.jsx';

/**
 * Pantalla de Inicio de Sesión (equivalente a la vista Login de AA4-EV02).
 * Consume POST /api/v1/auth/login mediante fetch sin almacenar contraseñas
 * en el navegador.
 */
function LoginPage({ mensajeInicial, onLoginExitoso, onIrARegistro }) {
  const [identificador, setIdentificador] = useState('');
  const [password, setPassword] = useState('');
  const [errores, setErrores] = useState({});
  const [mensajeError, setMensajeError] = useState('');
  const [mensajeExito, setMensajeExito] = useState(mensajeInicial || '');
  const [enviando, setEnviando] = useState(false);

  async function manejarEnvio(evento) {
    evento.preventDefault();
    setMensajeError('');
    setMensajeExito('');

    const nuevosErrores = {};
    if (!identificador.trim()) {
      nuevosErrores.identificador =
        'Ingrese su nombre de usuario o número de documento.';
    }
    if (!password) {
      nuevosErrores.password = 'Ingrese su contraseña.';
    }

    if (Object.keys(nuevosErrores).length > 0) {
      setErrores(nuevosErrores);
      return;
    }

    setErrores({});
    setEnviando(true);

    try {
      const resultado = await iniciarSesion(identificador, password);
      // Limpia inmediatamente la contraseña del estado local tras el envío
      setPassword('');

      if (!resultado.ok || !resultado.usuario) {
        setErrores(resultado.errores || {});
        setMensajeError(resultado.mensaje);
        return;
      }

      onLoginExitoso(resultado.usuario);
    } catch {
      setPassword('');
      setMensajeError(
        'No fue posible conectar con el servicio en este momento. Intenta nuevamente.'
      );
    } finally {
      setEnviando(false);
    }
  }

  return (
    <div className="auth-page">
      <main className="auth-card" aria-labelledby="titulo-login">
        <div className="auth-header">
          <div className="auth-badge-logo">
            <IconPulse size={28} />
          </div>
          <h1 id="titulo-login">Sistema PyP</h1>
          <p>Diario de Salud y Seguimiento Preventivo</p>
        </div>

        <AlertMessage
          tipo="success"
          mensaje={mensajeExito}
          onCerrar={() => setMensajeExito('')}
        />
        <AlertMessage
          tipo="error"
          mensaje={mensajeError}
          onCerrar={() => setMensajeError('')}
        />

        <form onSubmit={manejarEnvio} noValidate>
          <FormField
            id="login-identificador"
            name="identificador"
            label="Usuario o Número de Documento"
            value={identificador}
            onChange={(e) => {
              setIdentificador(e.target.value);
              if (errores.identificador) {
                setErrores((prev) => ({ ...prev, identificador: '' }));
              }
            }}
            placeholder="Ej: usuario.demo o 1002"
            autoComplete="username"
            error={errores.identificador}
            required
            disabled={enviando}
          />

          <FormField
            id="login-password"
            name="password"
            type="password"
            label="Contraseña"
            value={password}
            onChange={(e) => {
              setPassword(e.target.value);
              if (errores.password) {
                setErrores((prev) => ({ ...prev, password: '' }));
              }
            }}
            placeholder="Ingrese su contraseña"
            autoComplete="current-password"
            error={errores.password}
            required
            disabled={enviando}
          />

          <button
            type="submit"
            className="btn btn-primary btn-block"
            disabled={enviando}
          >
            {enviando ? 'Validando credenciales...' : 'Ingresar al Sistema'}
          </button>
        </form>

        <div className="auth-divider">¿Aún no tienes cuenta?</div>

        <button
          type="button"
          className="btn btn-secondary btn-block"
          onClick={onIrARegistro}
          disabled={enviando}
        >
          Crear Cuenta de Paciente
        </button>

        <div className="academic-note">
          <IconShield size={16} />
          <span>
            Prototipo académico local. Utiliza únicamente datos ficticios.
          </span>
        </div>
      </main>
      <div style={{ width: '100%', marginTop: '2rem' }}>
        <Footer />
      </div>
    </div>
  );
}

export default LoginPage;
