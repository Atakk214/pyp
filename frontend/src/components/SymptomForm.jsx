import { useState } from 'react';
import { crearSintoma } from '../services/sintomaService.js';
import AlertMessage from './AlertMessage.jsx';
import FormField from './FormField.jsx';
import IntensityBadge from './IntensityBadge.jsx';
import { IconPlus } from './Icons.jsx';

/**
 * Retorna la fecha local actual en formato AAAA-MM-DD para los campos tipo date.
 */
function obtenerFechaHoy() {
  const ahora = new Date();
  const anio = ahora.getFullYear();
  const mes = String(ahora.getMonth() + 1).padStart(2, '0');
  const dia = String(ahora.getDate()).padStart(2, '0');
  return `${anio}-${mes}-${dia}`;
}

/**
 * Retorna la hora local actual en formato HH:MM para los campos tipo time.
 */
function obtenerHoraActual() {
  const ahora = new Date();
  const horas = String(ahora.getHours()).padStart(2, '0');
  const minutos = String(ahora.getMinutes()).padStart(2, '0');
  return `${horas}:${minutos}`;
}

/**
 * Formulario reutilizable para registrar síntomas en el diario preventivo
 * (usado tanto en el Dashboard del Paciente como en el Panel de Personal de Salud).
 * Envía los datos directamente a POST /api/v1/sintomas.
 */
function SymptomForm({
  idUsuario,
  titulo = 'Registrar Nuevo Síntoma',
  subtitulo = 'Registra tus síntomas para llevar un seguimiento de tu salud.',
  textoBoton = 'Guardar Síntoma',
  varianteBoton = 'primary',
  onSintomaCreado,
}) {
  const [formData, setFormData] = useState({
    sintoma: '',
    intensidad: 5,
    fecha: obtenerFechaHoy(),
    hora: obtenerHoraActual(),
    observaciones: '',
  });
  const [errores, setErrores] = useState({});
  const [mensajeError, setMensajeError] = useState('');
  const [enviando, setEnviando] = useState(false);

  function manejarCambio(evento) {
    const { name, value } = evento.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
    if (errores[name]) {
      setErrores((prev) => ({ ...prev, [name]: '' }));
    }
  }

  function validarFormulario() {
    const nuevosErrores = {};
    const hoy = obtenerFechaHoy();

    if (!formData.sintoma.trim() || formData.sintoma.trim().length < 3) {
      nuevosErrores.sintoma =
        'Ingrese una descripción del síntoma (mínimo 3 caracteres).';
    }
    if (!formData.fecha) {
      nuevosErrores.fecha = 'La fecha del síntoma es obligatoria.';
    } else if (formData.fecha > hoy) {
      nuevosErrores.fecha = 'La fecha del síntoma no puede ser futura.';
    }
    if (!formData.hora) {
      nuevosErrores.hora = 'La hora es obligatoria.';
    }
    const intensidadNum = Number(formData.intensidad);
    if (Number.isNaN(intensidadNum) || intensidadNum < 0 || intensidadNum > 10) {
      nuevosErrores.intensidad = 'La intensidad debe estar entre 0 y 10.';
    }
    if (formData.observaciones.length > 500) {
      nuevosErrores.observaciones =
        'Las observaciones no deben superar los 500 caracteres.';
    }

    return nuevosErrores;
  }

  async function manejarEnvio(evento) {
    evento.preventDefault();
    setMensajeError('');

    const erroresLocales = validarFormulario();
    if (Object.keys(erroresLocales).length > 0) {
      setErrores(erroresLocales);
      return;
    }

    setEnviando(true);
    try {
      const resultado = await crearSintoma({
        idUsuario,
        ...formData,
      });

      if (!resultado.ok) {
        setErrores(resultado.errores || {});
        setMensajeError(resultado.mensaje);
        return;
      }

      // Limpia el formulario tras guardar exitosamente en el backend
      setFormData({
        sintoma: '',
        intensidad: 5,
        fecha: obtenerFechaHoy(),
        hora: obtenerHoraActual(),
        observaciones: '',
      });
      setErrores({});

      if (onSintomaCreado) {
        onSintomaCreado(resultado.sintoma);
      }
    } catch {
      setMensajeError(
        'No fue posible guardar el registro en este momento. Intenta nuevamente.'
      );
    } finally {
      setEnviando(false);
    }
  }

  return (
    <section className="section-card" aria-labelledby="titulo-form-sintoma">
      <div className="section-header">
        <div>
          <h3 id="titulo-form-sintoma" className="section-title">
            <IconPlus size={18} />
            <span>{titulo}</span>
          </h3>
          <p className="section-subtitle">{subtitulo}</p>
        </div>
      </div>

      <AlertMessage
        tipo="error"
        mensaje={mensajeError}
        onCerrar={() => setMensajeError('')}
      />

      <form onSubmit={manejarEnvio} noValidate>
        <div className="form-grid-2">
          <FormField
            id="sintoma-descripcion"
            name="sintoma"
            label="Descripción del síntoma"
            value={formData.sintoma}
            onChange={manejarCambio}
            placeholder="Ej: Cefalea leve, fatiga o molestia lumbar"
            error={errores.sintoma}
            required
            disabled={enviando}
          />

          <div className="form-group">
            <label htmlFor="sintoma-intensidad" className="form-label">
              Intensidad (escala 0 a 10)
              <span className="required-mark" aria-hidden="true">
                *
              </span>
            </label>
            <div className="intensity-range-row">
              <input
                id="sintoma-intensidad"
                name="intensidad"
                type="range"
                min="0"
                max="10"
                value={formData.intensidad}
                onChange={manejarCambio}
                disabled={enviando}
                aria-label="Intensidad del síntoma de 0 a 10"
              />
              <IntensityBadge intensidad={formData.intensidad} />
            </div>
            {errores.intensidad && (
              <span className="form-error" role="alert">
                {errores.intensidad}
              </span>
            )}
          </div>

          <FormField
            id="sintoma-fecha"
            name="fecha"
            type="date"
            label="Fecha del registro"
            value={formData.fecha}
            onChange={manejarCambio}
            max={obtenerFechaHoy()}
            error={errores.fecha}
            required
            disabled={enviando}
          />

          <FormField
            id="sintoma-hora"
            name="hora"
            type="time"
            label="Hora"
            value={formData.hora}
            onChange={manejarCambio}
            error={errores.hora}
            required
            disabled={enviando}
          />
        </div>

        <div style={{ marginTop: '0.95rem' }}>
          <FormField
            id="sintoma-observaciones"
            name="observaciones"
            label="Observaciones adicionales (opcional)"
            value={formData.observaciones}
            onChange={manejarCambio}
            placeholder="Ej: Mejoró con hidratación y pausa activa de 10 minutos"
            hint="Máximo 500 caracteres. Evita símbolos especiales."
            error={errores.observaciones}
            disabled={enviando}
          />
        </div>

        <div className="form-actions">
          <button
            type="submit"
            className={`btn btn-${varianteBoton}`}
            disabled={enviando}
          >
            <IconPlus size={16} />
            <span>{enviando ? 'Guardando...' : textoBoton}</span>
          </button>
        </div>
      </form>
    </section>
  );
}

export default SymptomForm;
