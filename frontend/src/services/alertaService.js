import { API_BASE_URL, parsearJsonSeguro } from './apiConfig.js';

/**
 * Servicio de solo consulta para alertas preventivas existentes.
 * Consume AlertaRestController (GET /api/v1/alertas/usuario/{idUsuario}).
 */
export async function listarAlertasPorUsuario(idUsuario) {
  const response = await fetch(
    `${API_BASE_URL}/api/v1/alertas/usuario/${encodeURIComponent(idUsuario)}`
  );
  const data = await parsearJsonSeguro(response);

  if (!response.ok) {
    throw new Error(
      data?.mensaje || 'No fue posible consultar las alertas preventivas.'
    );
  }

  return Array.isArray(data) ? data : [];
}
