import { useEffect } from 'react';

/**
 * Diálogo modal accesible para confirmar acciones destructivas
 * (por ejemplo, eliminar un síntoma del historial en MySQL).
 */
function ConfirmDialog({
  abierto,
  titulo,
  mensaje,
  textoConfirmar = 'Eliminar',
  cargando = false,
  onConfirmar,
  onCancelar,
}) {
  useEffect(() => {
    if (!abierto) {
      return undefined;
    }

    // Permite cerrar el diálogo presionando la tecla Escape
    function manejarTecla(evento) {
      if (evento.key === 'Escape' && !cargando) {
        onCancelar();
      }
    }

    window.addEventListener('keydown', manejarTecla);
    return () => window.removeEventListener('keydown', manejarTecla);
  }, [abierto, cargando, onCancelar]);

  if (!abierto) {
    return null;
  }

  return (
    <div
      className="modal-backdrop"
      role="dialog"
      aria-modal="true"
      aria-labelledby="modal-confirm-title"
    >
      <div className="modal-card">
        <h3 id="modal-confirm-title">{titulo}</h3>
        <p>{mensaje}</p>
        <div className="modal-actions">
          <button
            type="button"
            className="btn btn-secondary"
            onClick={onCancelar}
            disabled={cargando}
          >
            Cancelar
          </button>
          <button
            type="button"
            className="btn btn-danger"
            onClick={onConfirmar}
            disabled={cargando}
          >
            {cargando ? 'Eliminando...' : textoConfirmar}
          </button>
        </div>
      </div>
    </div>
  );
}

export default ConfirmDialog;
