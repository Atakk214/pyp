import { API_BASE_URL, parsearJsonSeguro } from './apiConfig.js';

/**
 * Servicio de autenticación del Sistema PyP.
 * Consume los endpoints de AuthRestController (GA7-220501096-AA5-EV01):
 * - POST /api/v1/auth/login
 * - POST /api/v1/auth/registro
 */

/**
 * Envía las credenciales al backend para autenticar un usuario.
 * @param {string} identificador Nombre de usuario (username) o documento.
 * @param {string} password Contraseña ingresada en el formulario.
 */
export async function iniciarSesion(identificador, password) {
  const response = await fetch(`${API_BASE_URL}/api/v1/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      identificador: identificador.trim(),
      password,
    }),
  });

  const data = await parsearJsonSeguro(response);

  if (!response.ok) {
    return {
      ok: false,
      status: response.status,
      mensaje:
        data?.mensaje ||
        'No fue posible iniciar sesión. Verifique sus credenciales.',
      errores: data?.errores || {},
    };
  }

  return {
    ok: true,
    status: response.status,
    mensaje: data?.mensaje || 'Autenticación satisfactoria.',
    usuario: data?.usuario || null,
  };
}

/**
 * Registra un nuevo paciente a través del endpoint público de registro.
 * El backend asigna automáticamente el rol PACIENTE y aplica hash BCrypt.
 * @param {object} datosFormulario Campos exactos esperados por RegistroRequest.
 */
export async function registrarPaciente(datosFormulario) {
  const payload = {
    idUsuario: datosFormulario.idUsuario.trim(),
    nombre: datosFormulario.nombre.trim(),
    fechaNacimiento: datosFormulario.fechaNacimiento,
    sexo: datosFormulario.sexo,
    edad: Number(datosFormulario.edad),
    telefono: datosFormulario.telefono.trim(),
    correo: datosFormulario.correo.trim(),
    pais: datosFormulario.pais.trim(),
    username: datosFormulario.username.trim(),
    password: datosFormulario.password,
    confirmarPassword: datosFormulario.confirmarPassword,
  };

  const response = await fetch(`${API_BASE_URL}/api/v1/auth/registro`, {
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
        'No se pudo completar el registro. Revise los datos ingresados.',
      errores: data?.errores || {},
    };
  }

  return {
    ok: true,
    status: response.status,
    mensaje: data?.mensaje || 'Usuario registrado exitosamente.',
    usuario: data?.usuario || null,
  };
}
