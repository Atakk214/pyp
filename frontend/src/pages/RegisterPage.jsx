import { useState } from 'react';
import { registrarPaciente } from '../services/authService.js';
import AlertMessage from '../components/AlertMessage.jsx';
import Footer from '../components/Footer.jsx';
import FormField from '../components/FormField.jsx';
import { IconPulse, IconShield } from '../components/Icons.jsx';

const OPCIONES_SEXO = [
  { value: '', label: '-- Seleccione --' },
  { value: 'FEMENINO', label: 'Femenino' },
  { value: 'MASCULINO', label: 'Masculino' },
  { value: 'OTRO', label: 'Otro' },
];

/**
 * Calcula una edad aproximada a partir de la fecha de nacimiento (AAAA-MM-DD)
 * para ayudar al usuario a diligenciar el formulario sin errores.
 */
function calcularEdadDesdeFecha(fechaTexto) {
  if (!fechaTexto) {
    return '';
  }
  const nacimiento = new Date(`${fechaTexto}T00:00:00`);
  if (Number.isNaN(nacimiento.getTime())) {
    return '';
  }
  const hoy = new Date();
  let edad = hoy.getFullYear() - nacimiento.getFullYear();
  const diferenciaMes = hoy.getMonth() - nacimiento.getMonth();
  if (
    diferenciaMes < 0 ||
    (diferenciaMes === 0 && hoy.getDate() < nacimiento.getDate())
  ) {
    edad -= 1;
  }
  return edad >= 0 && edad <= 120 ? String(edad) : '';
}

/**
 * Pantalla de Registro Público de Pacientes (equivalente a Registro de AA4-EV02).
 * Consume POST /api/v1/auth/registro y crea cuentas con rol PACIENTE.
 */
function RegisterPage({ onRegistroExitoso, onVolverLogin }) {
  const [formData, setFormData] = useState({
    idUsuario: '',
    nombre: '',
    fechaNacimiento: '',
    edad: '',
    sexo: '',
    telefono: '',
    correo: '',
    pais: 'Colombia',
    username: '',
    password: '',
    confirmarPassword: '',
  });
  const [errores, setErrores] = useState({});
  const [mensajeError, setMensajeError] = useState('');
  const [enviando, setEnviando] = useState(false);

  function manejarCambio(evento) {
    const { name, value } = evento.target;
    setFormData((prev) => {
      const actualizado = { ...prev, [name]: value };
      if (name === 'fechaNacimiento') {
        const edadSugerida = calcularEdadDesdeFecha(value);
        if (edadSugerida !== '') {
          actualizado.edad = edadSugerida;
        }
      }
      return actualizado;
    });

    if (errores[name]) {
      setErrores((prev) => ({ ...prev, [name]: '' }));
    }
  }

  function validarCampos() {
    const nuevosErrores = {};

    if (!/^[0-9]{4,20}$/.test(formData.idUsuario.trim())) {
      nuevosErrores.idUsuario =
        'El documento debe tener entre 4 y 20 dígitos numéricos.';
    }
    if (formData.nombre.trim().length < 3) {
      nuevosErrores.nombre =
        'El nombre completo debe tener al menos 3 caracteres.';
    }
    if (!formData.fechaNacimiento) {
      nuevosErrores.fechaNacimiento = 'La fecha de nacimiento es obligatoria.';
    }
    const edadNum = Number(formData.edad);
    if (
      formData.edad === '' ||
      Number.isNaN(edadNum) ||
      !Number.isInteger(edadNum) ||
      edadNum < 0 ||
      edadNum > 120
    ) {
      nuevosErrores.edad = 'Ingrese una edad entera válida entre 0 y 120 años.';
    }
    if (!formData.sexo) {
      nuevosErrores.sexo = 'Seleccione el género o sexo biológico.';
    }
    if (!/^[0-9]{7,15}$/.test(formData.telefono.trim())) {
      nuevosErrores.telefono =
        'El teléfono debe tener entre 7 y 15 dígitos numéricos.';
    }
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(formData.correo.trim())) {
      nuevosErrores.correo = 'Ingrese un correo electrónico válido.';
    }
    if (formData.pais.trim().length < 2) {
      nuevosErrores.pais = 'El país de residencia es obligatorio.';
    }
    if (!/^[a-zA-Z0-9._-]{4,50}$/.test(formData.username.trim())) {
      nuevosErrores.username =
        'El usuario debe tener entre 4 y 50 caracteres (sin espacios ni símbolos).';
    }
    if (formData.password.length < 4 || formData.password.length > 50) {
      nuevosErrores.password =
        'La contraseña debe tener entre 4 y 50 caracteres.';
    }
    if (formData.confirmarPassword !== formData.password) {
      nuevosErrores.confirmarPassword =
        'La confirmación de contraseña no coincide.';
    }

    return nuevosErrores;
  }

  async function manejarEnvio(evento) {
    evento.preventDefault();
    setMensajeError('');

    const erroresLocales = validarCampos();
    if (Object.keys(erroresLocales).length > 0) {
      setErrores(erroresLocales);
      return;
    }

    setErrores({});
    setEnviando(true);

    try {
      const resultado = await registrarPaciente(formData);

      // Limpia las contraseñas en memoria inmediatamente después del envío
      setFormData((prev) => ({
        ...prev,
        password: '',
        confirmarPassword: '',
      }));

      if (!resultado.ok) {
        setErrores(resultado.errores || {});
        setMensajeError(resultado.mensaje);
        return;
      }

      onRegistroExitoso(
        `Cuenta registrada correctamente para ${resultado.usuario?.nombre || formData.nombre}. Ya puedes iniciar sesión.`
      );
    } catch {
      setMensajeError(
        'No fue posible conectar con el servicio en este momento. Intenta nuevamente.'
      );
    } finally {
      setEnviando(false);
    }
  }

  return (
    <div className="auth-page">
      <main className="auth-card wide" aria-labelledby="titulo-registro">
        <div className="auth-header">
          <div className="auth-badge-logo">
            <IconPulse size={28} />
          </div>
          <h1 id="titulo-registro">Crear Cuenta — Sistema PyP</h1>
          <p>
            Completa tus datos para crear tu cuenta de paciente y comenzar tu
            seguimiento preventivo.
          </p>
        </div>

        <AlertMessage
          tipo="error"
          mensaje={mensajeError}
          onCerrar={() => setMensajeError('')}
        />

        <form onSubmit={manejarEnvio} noValidate>
          <div className="form-grid-2">
            <FormField
              id="reg-documento"
              name="idUsuario"
              label="Número de Documento"
              value={formData.idUsuario}
              onChange={manejarCambio}
              placeholder="Ej: 1098765432"
              error={errores.idUsuario}
              required
              disabled={enviando}
            />

            <FormField
              id="reg-nombre"
              name="nombre"
              label="Nombre Completo"
              value={formData.nombre}
              onChange={manejarCambio}
              placeholder="Ej: Laura Camila Prueba"
              error={errores.nombre}
              required
              disabled={enviando}
            />

            <FormField
              id="reg-fecha"
              name="fechaNacimiento"
              type="date"
              label="Fecha de Nacimiento"
              value={formData.fechaNacimiento}
              onChange={manejarCambio}
              error={errores.fechaNacimiento}
              required
              disabled={enviando}
            />

            <FormField
              id="reg-edad"
              name="edad"
              type="number"
              label="Edad (0 a 120 años)"
              value={formData.edad}
              onChange={manejarCambio}
              placeholder="Ej: 24"
              min={0}
              max={120}
              error={errores.edad}
              required
              disabled={enviando}
            />

            <FormField
              id="reg-sexo"
              name="sexo"
              type="select"
              label="Género / Sexo Biológico"
              value={formData.sexo}
              onChange={manejarCambio}
              options={OPCIONES_SEXO}
              error={errores.sexo}
              required
              disabled={enviando}
            />

            <FormField
              id="reg-telefono"
              name="telefono"
              label="Teléfono de Contacto"
              value={formData.telefono}
              onChange={manejarCambio}
              placeholder="Ej: 3124567890"
              error={errores.telefono}
              required
              disabled={enviando}
            />

            <FormField
              id="reg-correo"
              name="correo"
              type="email"
              label="Correo Electrónico"
              value={formData.correo}
              onChange={manejarCambio}
              placeholder="Ej: paciente.demo@sistemapyp.edu.co"
              error={errores.correo}
              required
              disabled={enviando}
            />

            <FormField
              id="reg-pais"
              name="pais"
              label="País de Residencia"
              value={formData.pais}
              onChange={manejarCambio}
              placeholder="Ej: Colombia"
              error={errores.pais}
              required
              disabled={enviando}
            />

            <FormField
              id="reg-rol"
              name="rolVisual"
              label="Rol asignado automáticamente"
              value="PACIENTE"
              onChange={() => {}}
              readOnly
              hint="El registro público siempre crea cuentas con rol PACIENTE."
            />

            <FormField
              id="reg-username"
              name="username"
              label="Nombre de Usuario"
              value={formData.username}
              onChange={manejarCambio}
              placeholder="Ej: laura.prueba"
              autoComplete="username"
              error={errores.username}
              required
              disabled={enviando}
            />

            <FormField
              id="reg-password"
              name="password"
              type="password"
              label="Contraseña (4 a 50 caracteres)"
              value={formData.password}
              onChange={manejarCambio}
              placeholder="Ingrese una contraseña segura"
              autoComplete="new-password"
              error={errores.password}
              required
              disabled={enviando}
            />

            <FormField
              id="reg-confirmar"
              name="confirmarPassword"
              type="password"
              label="Confirmar Contraseña"
              value={formData.confirmarPassword}
              onChange={manejarCambio}
              placeholder="Repita su contraseña"
              autoComplete="new-password"
              error={errores.confirmarPassword}
              required
              disabled={enviando}
            />
          </div>

          <div className="form-actions">
            <button
              type="button"
              className="btn btn-secondary"
              onClick={onVolverLogin}
              disabled={enviando}
            >
              Volver al Inicio de Sesión
            </button>
            <button
              type="submit"
              className="btn btn-primary"
              disabled={enviando}
            >
              {enviando ? 'Registrando cuenta...' : 'Registrar Cuenta'}
            </button>
          </div>
        </form>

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

export default RegisterPage;
