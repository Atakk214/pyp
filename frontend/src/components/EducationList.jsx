import { IconBook, IconExternalLink } from './Icons.jsx';

/**
 * Componente reutilizable de Educación en Salud (compartido por paciente
 * y personal de salud). Muestra el material educativo de promoción y prevención.
 */
function EducationList({ contenidos, cargando }) {
  return (
    <section className="section-card" aria-labelledby="titulo-educacion">
      <div className="section-header">
        <div>
          <h3 id="titulo-educacion" className="section-title">
            <IconBook size={18} />
            <span>Educación en Salud</span>
          </h3>
          <p className="section-subtitle">
            Guías y recomendaciones de autocuidado, promoción y prevención.
          </p>
        </div>
        <span className="badge badge-salud">
          {contenidos.length} {contenidos.length === 1 ? 'recurso' : 'recursos'}
        </span>
      </div>

      {cargando ? (
        <div className="loading-state" role="status">
          <div className="spinner" />
          <p>Cargando material educativo...</p>
        </div>
      ) : contenidos.length === 0 ? (
        <div className="empty-state">
          <div className="empty-state-icon">
            <IconBook size={22} />
          </div>
          <h4>Sin contenidos disponibles</h4>
          <p>No hay recursos educativos registrados en este momento.</p>
        </div>
      ) : (
        <div className="education-grid">
          {contenidos.map((item) => (
            <article key={item.idContenido} className="education-card">
              <div className="education-card-badge">Promoción y Prevención</div>
              <h4>{item.titulo}</h4>
              <p>{item.descripcion}</p>
              {item.url && (
                <a
                  href={item.url}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="btn btn-secondary btn-sm education-link"
                >
                  <span>Consultar recurso</span>
                  <IconExternalLink size={14} />
                </a>
              )}
            </article>
          ))}
        </div>
      )}
    </section>
  );
}

export default EducationList;
