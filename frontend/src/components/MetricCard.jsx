/**
 * Tarjeta reutilizable de indicadores numéricos del diario preventivo
 * (equivalente a las tarjetas KPI definidas en AA4-EV02 y las vistas previas).
 */
function MetricCard({ titulo, valor, subtitulo, tono = 'primary', icono }) {
  return (
    <article className={`metric-card tone-${tono}`}>
      <div className="metric-content">
        <span className="metric-title">{titulo}</span>
        <span className="metric-value">{valor}</span>
        {subtitulo && <span className="metric-subtitle">{subtitulo}</span>}
      </div>
      {icono && <div className="metric-icon">{icono}</div>}
    </article>
  );
}

export default MetricCard;
