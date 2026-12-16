import { API_BASE_URL, parsearJsonSeguro } from './apiConfig.js';

/**
 * Servicio de consulta de usuarios para el panel del personal de salud.
 * Consume los endpoints existentes de UsuarioRestController:
 * - GET /api/v1/usuarios
 * - GET /api/v1/usuarios/tipo/{tipo}
 */

/**
 * Lista todos los usuarios registrados (sin contraseñas).
 */
export async function listarTodosLosUsuarios() {
  const response = await fetch(`${API_BASE_URL}/api/v1/usuarios`);
  const data = await parsearJsonSeguro(response);

  if (!response.ok) {
    throw new Error(
      data?.mensaje || 'No fue posible consultar el listado de usuarios.'
    );
  }

  return Array.isArray(data) ? data : [];
}

/**
 * Lista los usuarios filtrados por rol ('PACIENTE' o 'PERSONAL_SALUD').
 * @param {string} tipoUsuario Rol a consultar.
 */
export async function listarUsuariosPorTipo(tipoUsuario) {
  const response = await fetch(
    `${API_BASE_URL}/api/v1/usuarios/tipo/${encodeURIComponent(tipoUsuario)}`
  );
  const data = await parsearJsonSeguro(response);

  if (!response.ok) {
    throw new Error(
      data?.mensaje || 'No fue posible consultar los usuarios por rol.'
    );
  }

  return Array.isArray(data) ? data : [];
}
