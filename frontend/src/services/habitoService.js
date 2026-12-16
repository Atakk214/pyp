import { API_BASE_URL, parsearJsonSeguro } from './apiConfig.js';

/**
 * Servicio para consultar y gestionar hábitos saludables.
 * Consume HabitoRestController (/api/v1/habitos).
 */

export async function listarHabitosPorUsuario(idUsuario) {
  const response = await fetch(
    `${API_BASE_URL}/api/v1/habitos/usuario/${encodeURIComponent(idUsuario)}`
  );
  const data = await parsearJsonSeguro(response);

  if (!response.ok) {
    throw new Error(
      data?.mensaje || 'No fue posible consultar los hábitos saludables.'
    );
  }

  return Array.isArray(data) ? data : [];
}

export async function crearHabito(habito) {
  const payload = {
    idUsuario: habito.idUsuario,
    habito: habito.habito.trim(),
    frecuencia: habito.frecuencia.trim(),
  };

  const response = await fetch(`${API_BASE_URL}/api/v1/habitos`, {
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
        'No fue posible guardar el hábito. Verifica los campos ingresados.',
      errores: data?.errores || {},
    };
  }

  return {
    ok: true,
    status: response.status,
    habito: data,
  };
}

export async function eliminarHabito(idHabito) {
  const response = await fetch(
    `${API_BASE_URL}/api/v1/habitos/${encodeURIComponent(idHabito)}`,
    { method: 'DELETE' }
  );

  if (!response.ok) {
    const data = await parsearJsonSeguro(response);
    throw new Error(data?.mensaje || 'No fue posible eliminar el hábito.');
  }

  return true;
}
