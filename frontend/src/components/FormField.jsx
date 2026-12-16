import { useState } from 'react';
import { IconEye, IconEyeOff } from './Icons.jsx';

/**
 * Campo de formulario accesible y reutilizable.
 * Soporta inputs estándar, selects y campos de contraseña con botón mostrar/ocultar.
 */
function FormField({
  id,
  label,
  type = 'text',
  name,
  value,
  onChange,
  placeholder,
  error,
  hint,
  required = false,
  disabled = false,
  readOnly = false,
  options = [],
  min,
  max,
  autoComplete,
}) {
  const [mostrarPassword, setMostrarPassword] = useState(false);
  const esPassword = type === 'password';
  const tipoInput = esPassword && mostrarPassword ? 'text' : type;
  const errorId = error ? `${id}-error` : undefined;

  return (
    <div className="form-group">
      <label htmlFor={id} className="form-label">
        {label}
        {required && (
          <span className="required-mark" aria-hidden="true">
            *
          </span>
        )}
      </label>

      {type === 'select' ? (
        <select
          id={id}
          name={name}
          value={value}
          onChange={onChange}
          disabled={disabled}
          aria-invalid={Boolean(error)}
          aria-describedby={errorId}
          className={`form-control ${error ? 'is-invalid' : ''}`}
        >
          {options.map((opcion) => (
            <option key={opcion.value} value={opcion.value}>
              {opcion.label}
            </option>
          ))}
        </select>
      ) : esPassword ? (
        <div className="password-wrap">
          <input
            id={id}
            name={name}
            type={tipoInput}
            value={value}
            onChange={onChange}
            placeholder={placeholder}
            disabled={disabled}
            readOnly={readOnly}
            autoComplete={autoComplete}
            aria-invalid={Boolean(error)}
            aria-describedby={errorId}
            className={`form-control ${error ? 'is-invalid' : ''}`}
          />
          <button
            type="button"
            className="password-toggle-btn"
            onClick={() => setMostrarPassword((prev) => !prev)}
            aria-label={
              mostrarPassword ? 'Ocultar contraseña' : 'Mostrar contraseña'
            }
          >
            {mostrarPassword ? <IconEyeOff size={18} /> : <IconEye size={18} />}
          </button>
        </div>
      ) : (
        <input
          id={id}
          name={name}
          type={tipoInput}
          value={value}
          onChange={onChange}
          placeholder={placeholder}
          disabled={disabled}
          readOnly={readOnly}
          min={min}
          max={max}
          autoComplete={autoComplete}
          aria-invalid={Boolean(error)}
          aria-describedby={errorId}
          className={`form-control ${error ? 'is-invalid' : ''}`}
        />
      )}

      {error && (
        <span id={errorId} className="form-error" role="alert">
          {error}
        </span>
      )}
      {!error && hint && <span className="form-hint">{hint}</span>}
    </div>
  );
}

export default FormField;
