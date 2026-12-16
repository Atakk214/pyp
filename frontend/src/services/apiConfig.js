/**
 * Configuración centralizada de la URL base de la API REST (Spring Boot).
 * Por defecto apunta al entorno académico local en el puerto 8080.
 */
export const API_BASE_URL =
  import.meta.env.VITE_API_URL || 'http://localhost:8080';

/**
 * Función auxiliar para interpretar respuestas JSON de forma segura.
 * Algunos endpoints como DELETE responden 204 No Content sin cuerpo JSON.
 */
export async function parsearJsonSeguro(response) {
  const texto = await response.text();
  if (!texto) {
    return null;
  }
  try {
    return JSON.parse(texto);
  } catch {
    return null;
  }
}
