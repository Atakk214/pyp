/**
 * Etiqueta visual reutilizable que clasifica la intensidad del síntoma (0 a 10).
 * - 7 a 10: Alta (rojo)
 * - 4 a 6: Moderada (ámbar)
 * - 0 a 3: Leve (verde)
 */
function IntensityBadge({ intensidad }) {
  const valor = Number(intensidad);
  let clase = 'badge-baja';
  let nivel = 'Leve';

  if (valor >= 7) {
    clase = 'badge-alta';
    nivel = 'Alta';
  } else if (valor >= 4) {
    clase = 'badge-media';
    nivel = 'Moderada';
  }

  return (
    <span className={`badge ${clase}`}>
      {valor}/10 · {nivel}
    </span>
  );
}

export default IntensityBadge;
