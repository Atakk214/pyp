import { IconHeart, IconTrash } from './Icons.jsx';

/**
 * Lista/tabla reutilizable de hábitos saludables.
 * - En el panel del paciente permite eliminar (`permitirEliminar={true}`).
 * - En el panel del personal de salud es estrictamente de consulta (`permitirEliminar={false}`).
 *   Nota: esta restricción aplica en el front-end; la autorización en el servidor queda pendiente.
 */
function HabitList({
  habitos,
  cargando,
  titulo = 'Mis Hábitos Saludables',
  subtitulo = 'Rutinas activas de cuidado preventivo.',
  textoVacio = 'Aún no hay hábitos saludables registrados.',
  permitirEliminar = false,
  onSolicitarEliminar,
}) {
  const mostrarAcciones = Boolean(permitirEliminar && onSolicitarEliminar);

  return (
    <section className="section-card" aria-labelledby="titulo-lista-habitos">
      <div className="section-header">
        <div>
          <h3 id="titulo-lista-habitos" className="section-title">
            <IconHeart size={18} />
            <span>{titulo}</span>
          </h3>
          <p className="section-subtitle">{subtitulo}</p>
        </div>
        <span className="badge badge-paciente">
          {habitos.length} {habitos.length === 1 ? 'hábito' : 'hábitos'}
        </span>
      </div>

      {cargando ? (
        <div className="loading-state" role="status">
          <div className="spinner" />
          <p>Cargando hábitos saludables...</p>
        </div>
      ) : habitos.length === 0 ? (
        <div className="empty-state">
          <div className="empty-state-icon">
            <IconHeart size={22} />
          </div>
          <h4>Sin hábitos registrados</h4>
          <p>{textoVacio}</p>
        </div>
      ) : (
        <div className="table-responsive">
          <table className="data-table">
            <thead>
              <tr>
                <th>Hábito saludable</th>
                <th>Frecuencia</th>
                {mostrarAcciones && <th style={{ textAlign: 'center' }}>Acción</th>}
              </tr>
            </thead>
            <tbody>
              {habitos.map((item) => (
                <tr key={item.idHabito}>
                  <td className="symptom-name-cell">{item.habito}</td>
                  <td>
                    <span className="badge badge-salud">{item.frecuencia}</span>
                  </td>
                  {mostrarAcciones && (
                    <td style={{ textAlign: 'center', whiteSpace: 'nowrap' }}>
                      <button
                        type="button"
                        className="btn btn-danger-outline btn-sm"
                        onClick={() => onSolicitarEliminar(item)}
                        aria-label={`Eliminar hábito ${item.habito}`}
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

export default HabitList;
