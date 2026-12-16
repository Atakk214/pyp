import { API_BASE_URL, parsearJsonSeguro } from './apiConfig.js';

/**
 * Servicio de consulta para material educativo de promoción y prevención.
 * Consume ContenidoRestController (GET /api/v1/contenidos).
 */
export async function listarContenidosEducativos() {
  const response = await fetch(`${API_BASE_URL}/api/v1/contenidos`);
  const data = await parsearJsonSeguro(response);

  if (!response.ok) {
    throw new Error(
      data?.mensaje || 'No fue posible cargar el material educativo en salud.'
    );
  }

  return Array.isArray(data) ? data : [];
}
