import IntensityBadge from './IntensityBadge.jsx';
import { IconClipboard, IconTrash } from './Icons.jsx';

/**
 * Formatea la hora recibida de Spring Boot (HH:mm:ss) a HH:mm para lectura limpia.
 */
function formatearHora(hora) {
  if (!hora) {
    return '--:--';
  }
  return String(hora).slice(0, 5);
}

/**
 * Tabla reutilizable para consultar el historial de síntomas del paciente.
 * Incluye estado de carga, estado vacío y control condicional de eliminación
 * mediante la prop `permitirEliminar` (habilitada solo para el panel del paciente;
 * la autorización definitiva en el servidor queda pendiente para fases posteriores).
 */
function SymptomTable({
  sintomas,
  cargando,
  titulo = 'Historial de Síntomas',
  subtitulo = 'Consulta el historial de síntomas registrados.',
  textoVacio = 'Aún no hay síntomas registrados en este diario preventivo.',
  permitirEliminar = false,
  onSolicitarEliminar,
}) {
  const mostrarAcciones = Boolean(permitirEliminar && onSolicitarEliminar);

  return (
    <section className="section-card" aria-labelledby="titulo-historial-sintomas">
      <div className="section-header">
        <div>
          <h3 id="titulo-historial-sintomas" className="section-title">
            <IconClipboard size={18} />
            <span>{titulo}</span>
          </h3>
          <p className="section-subtitle">{subtitulo}</p>
        </div>
        <span className="badge badge-paciente">
          {sintomas.length} {sintomas.length === 1 ? 'registro' : 'registros'}
        </span>
      </div>

      {cargando ? (
        <div className="loading-state" role="status">
          <div className="spinner" />
          <p>Cargando historial de síntomas...</p>
        </div>
      ) : sintomas.length === 0 ? (
        <div className="empty-state">
          <div className="empty-state-icon">
            <IconClipboard size={22} />
          </div>
          <h4>Sin registros todavía</h4>
          <p>{textoVacio}</p>
        </div>
      ) : (
        <div className="table-responsive">
          <table className="data-table">
            <thead>
              <tr>
                <th>Fecha y hora</th>
                <th>Síntoma / Hallazgo</th>
                <th>Intensidad</th>
                <th>Observaciones</th>
                {mostrarAcciones && <th style={{ textAlign: 'center' }}>Acción</th>}
              </tr>
            </thead>
            <tbody>
              {sintomas.map((item) => (
                <tr key={item.idSintoma}>
                  <td className="datetime-cell">
                    {item.fecha} · {formatearHora(item.hora)}
                  </td>
                  <td className="symptom-name-cell">{item.sintoma}</td>
                  <td>
                    <IntensityBadge intensidad={item.intensidad} />
                  </td>
                  <td>
                    {item.observaciones && item.observaciones.trim()
                      ? item.observaciones
                      : 'Sin observaciones'}
                  </td>
                  {mostrarAcciones && (
                    <td style={{ textAlign: 'center', whiteSpace: 'nowrap' }}>
                      <button
                        type="button"
                        className="btn btn-danger-outline btn-sm"
                        onClick={() => onSolicitarEliminar(item)}
                        aria-label={`Eliminar síntoma ${item.sintoma}`}
                      >
                        <IconTrash size={14} />
                        <span>Eliminar</span>
                      </button>
                    </td>
                  )}
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}

export default SymptomTable;
