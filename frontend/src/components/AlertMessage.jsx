import { IconAlert, IconCheckCircle, IconShield } from './Icons.jsx';

/**
 * Componente reutilizable para mostrar notificaciones de éxito, error o información.
 * Utiliza role="alert" y aria-live="polite" para accesibilidad con lectores de pantalla.
 */
function AlertMessage({ tipo = 'info', mensaje, onCerrar }) {
  if (!mensaje) {
    return null;
  }

  const claseTipo =
    tipo === 'success'
      ? 'alert-success'
      : tipo === 'error'
        ? 'alert-error'
        : 'alert-info';

  const Icono =
    tipo === 'success'
      ? IconCheckCircle
      : tipo === 'error'
        ? IconAlert
        : IconShield;

  return (
    <div className={`alert ${claseTipo}`} role="alert" aria-live="polite">
      <div className="alert-body">
        <Icono size={18} />
        <span>{mensaje}</span>
      </div>
      {onCerrar && (
        <button
          type="button"
          className="alert-close"
          onClick={onCerrar}
          aria-label="Cerrar notificación"
        >
          &times;
        </button>
      )}
    </div>
  );
}

export default AlertMessage;
