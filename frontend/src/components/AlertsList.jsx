import { IconBell } from './Icons.jsx';

function formatearHora(hora) {
  if (!hora) {
    return '--:--';
  }
  return String(hora).slice(0, 5);
}

function claseNivelAlerta(nivel) {
  const texto = String(nivel || '').toUpperCase();
  if (texto === 'ALTA') {
    return 'badge-alta';
  }
  if (texto === 'MEDIA') {
    return 'badge-media';
  }
  return 'badge-baja';
}

/**
 * Componente de solo consulta para visualizar las alertas preventivas existentes
 * del paciente (las alertas pertenecen al sistema y no se crean manualmente aquí).
 */
function AlertsList({ alertas, cargando }) {
  return (
    <section className="section-card" aria-labelledby="titulo-alertas">
      <div className="section-header">
        <div>
          <h3 id="titulo-alertas" className="section-title">
            <IconBell size={18} />
            <span>Mis Alertas Preventivas</span>
          </h3>
          <p className="section-subtitle">
            Consulta los avisos y recordatorios preventivos asociados a tu cuenta.
          </p>
        </div>
        <span className="badge badge-paciente">
          {alertas.length} {alertas.length === 1 ? 'alerta' : 'alertas'}
        </span>
      </div>

      {cargando ? (
        <div className="loading-state" role="status">
          <div className="spinner" />
          <p>Cargando alertas preventivas...</p>
        </div>
      ) : alertas.length === 0 ? (
        <div className="empty-state">
          <div className="empty-state-icon">
            <IconBell size={22} />
          </div>
          <h4>Sin alertas activas</h4>
          <p>
            No tienes alertas preventivas registradas en este momento. Continúa
            registrando tus síntomas y hábitos saludables.
          </p>
        </div>
      ) : (
        <div className="alerts-stack">
          {alertas.map((alerta) => (
            <article key={alerta.idAlerta} className="preventive-alert-item">
              <div className="preventive-alert-top">
                <span className="datetime-cell">
                  {alerta.fecha} · {formatearHora(alerta.hora)}
                </span>
                <span className={`badge ${claseNivelAlerta(alerta.nivel)}`}>
                  Prioridad {alerta.nivel}
                </span>
              </div>
              <p className="preventive-alert-message">{alerta.mensaje}</p>
            </article>
          ))}
        </div>
      )}
    </section>
  );
}

export default AlertsList;
