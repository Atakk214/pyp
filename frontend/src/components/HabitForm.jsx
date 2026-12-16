import { useState } from 'react';
import { crearHabito } from '../services/habitoService.js';
import AlertMessage from './AlertMessage.jsx';
import FormField from './FormField.jsx';
import { IconHeart, IconPlus } from './Icons.jsx';

/**
 * Formulario reutilizable para que el paciente registre nuevos hábitos saludables.
 */
function HabitForm({ idUsuario, onHabitoCreado }) {
  const [habito, setHabito] = useState('');
  const [frecuencia, setFrecuencia] = useState('');
  const [errores, setErrores] = useState({});
  const [mensajeError, setMensajeError] = useState('');
  const [enviando, setEnviando] = useState(false);

  function validar() {
    const nuevos = {};
    if (!habito.trim() || habito.trim().length < 3) {
      nuevos.habito = 'Describe el hábito saludable (mínimo 3 caracteres).';
    }
    if (!frecuencia.trim() || frecuencia.trim().length < 2) {
      nuevos.frecuencia = 'Indica la frecuencia (por ejemplo: Diario).';
    }
    return nuevos;
  }

  async function manejarEnvio(evento) {
    evento.preventDefault();
    setMensajeError('');

    const erroresLocales = validar();
    if (Object.keys(erroresLocales).length > 0) {
      setErrores(erroresLocales);
      return;
    }

    setEnviando(true);
    try {
      const resultado = await crearHabito({ idUsuario, habito, frecuencia });

      if (!resultado.ok) {
        setErrores(resultado.errores || {});
        setMensajeError(resultado.mensaje);
        return;
      }

      setHabito('');
      setFrecuencia('');
      setErrores({});

      if (onHabitoCreado) {
        onHabitoCreado(resultado.habito);
      }
    } catch {
      setMensajeError(
        'No fue posible guardar el hábito en este momento. Intenta nuevamente.'
      );
    } finally {
      setEnviando(false);
    }
  }

  return (
    <section className="section-card" aria-labelledby="titulo-form-habito">
      <div className="section-header">
        <div>
          <h3 id="titulo-form-habito" className="section-title">
            <IconHeart size={18} />
            <span>Registrar Nuevo Hábito Saludable</span>
          </h3>
          <p className="section-subtitle">
            Agrega rutinas preventivas para acompañar tu cuidado diario.
          </p>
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
            id="habito-descripcion"
            name="habito"
            label="Hábito saludable"
            value={habito}
            onChange={(e) => {
              setHabito(e.target.value);
              if (errores.habito) {
                setErrores((prev) => ({ ...prev, habito: '' }));
              }
            }}
            placeholder="Ej: Caminar 30 minutos o tomar 2 litros de agua"
            error={errores.habito}
            required
            disabled={enviando}
          />

          <FormField
            id="habito-frecuencia"
            name="frecuencia"
            label="Frecuencia"
            value={frecuencia}
            onChange={(e) => {
              setFrecuencia(e.target.value);
              if (errores.frecuencia) {
                setErrores((prev) => ({ ...prev, frecuencia: '' }));
              }
            }}
            placeholder="Ej: Diario, 3 veces por semana"
            error={errores.frecuencia}
            required
            disabled={enviando}
          />
        </div>

        <div className="form-actions">
          <button type="submit" className="btn btn-primary" disabled={enviando}>
            <IconPlus size={16} />
            <span>{enviando ? 'Guardando...' : 'Guardar Hábito'}</span>
          </button>
        </div>
      </form>
    </section>
  );
}

export default HabitForm;
