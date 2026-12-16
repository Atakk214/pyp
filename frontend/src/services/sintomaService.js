import { API_BASE_URL, parsearJsonSeguro } from './apiConfig.js';

/**
 * Servicio para gestionar el diario preventivo de síntomas.
 * Consume los endpoints existentes de SintomaRestController:
 * - GET    /api/v1/sintomas
 * - GET    /api/v1/sintomas/usuario/{idUsuario}
 * - POST   /api/v1/sintomas
 * - DELETE /api/v1/sintomas/{id}
 */

/**
 * Obtiene todos los registros de síntomas del sistema (usado en indicadores de salud).
 */
export async function listarTodosLosSintomas() {
  const response = await fetch(`${API_BASE_URL}/api/v1/sintomas`);
  const data = await parsearJsonSeguro(response);

  if (!response.ok) {
    throw new Error(
      data?.mensaje || 'No fue posible consultar el listado general de síntomas.'
    );
  }

  return Array.isArray(data) ? data : [];
}

/**
 * Obtiene el historial de síntomas de un paciente específico por su documento.
 * @param {string} idUsuario Número de documento del paciente.
 */
export async function listarSintomasPorUsuario(idUsuario) {
  const response = await fetch(
    `${API_BASE_URL}/api/v1/sintomas/usuario/${encodeURIComponent(idUsuario)}`
  );
  const data = await parsearJsonSeguro(response);

  if (!response.ok) {
    throw new Error(
      data?.mensaje || 'No fue posible consultar el historial de síntomas.'
    );
  }

  return Array.isArray(data) ? data : [];
}

/**
 * Registra un nuevo síntoma en MySQL.
 * @param {object} sintoma Datos del síntoma acordes a la entidad Sintoma.
 */
export async function crearSintoma(sintoma) {
  const payload = {
    idUsuario: sintoma.idUsuario,
    sintoma: sintoma.sintoma.trim(),
    fecha: sintoma.fecha,
    hora: sintoma.hora,
    intensidad: Number(sintoma.intensidad),
    observaciones: sintoma.observaciones ? sintoma.observaciones.trim() : '',
  };

  const response = await fetch(`${API_BASE_URL}/api/v1/sintomas`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(payload),
  });

  const data = await parsearJsonSeguro(response);

  if (!response.ok) {
    return {
      ok: false,
      status: response.status,
      mensaje:
        data?.mensaje ||
        'No se pudo guardar el síntoma. Verifique los campos ingresados.',
      errores: data?.errores || {},
    };
  }

  return {
    ok: true,
    status: response.status,
    sintoma: data,
  };
}

/**
 * Elimina un registro de síntoma por su identificador numérico.
 * @param {number} idSintoma ID del síntoma a eliminar.
 */
export async function eliminarSintoma(idSintoma) {
  const response = await fetch(
    `${API_BASE_URL}/api/v1/sintomas/${encodeURIComponent(idSintoma)}`,
    { method: 'DELETE' }
  );

  if (!response.ok) {
    const data = await parsearJsonSeguro(response);
    throw new Error(
      data?.mensaje || 'No fue posible eliminar el registro de síntoma.'
    );
  }

  return true;
}
