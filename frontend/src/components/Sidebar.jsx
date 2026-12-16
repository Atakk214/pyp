import { useEffect } from 'react';
import { IconClose } from './Icons.jsx';

/**
 * Menú lateral responsive reutilizable para organizar los módulos del paciente
 * y del personal de salud, conservando la paleta azul índigo y malva.
 * - Escritorio (> 960px): columna lateral fija.
 * - Tablet y móvil (<= 960px): panel deslizable (drawer) con cierre por botón o Escape.
 */
function Sidebar({
  titulo = 'Navegación',
  items,
  seccionActiva,
  onSeleccionar,
  abiertoMovil,
  onCerrarMovil,
  tema = 'paciente',
}) {
  useEffect(() => {
    if (!abiertoMovil) {
      return undefined;
    }

    function manejarTecla(evento) {
      if (evento.key === 'Escape') {
        onCerrarMovil();
      }
    }

    window.addEventListener('keydown', manejarTecla);
    return () => window.removeEventListener('keydown', manejarTecla);
  }, [abiertoMovil, onCerrarMovil]);

  function elegirSeccion(id) {
    onSeleccionar(id);
    if (onCerrarMovil) {
      onCerrarMovil();
    }
  }

  return (
    <>
      {abiertoMovil && (
        <div
          className="sidebar-backdrop"
          onClick={onCerrarMovil}
          aria-hidden="true"
        />
      )}

      <aside
        className={`sidebar ${abiertoMovil ? 'open' : ''} theme-${tema}`}
        aria-label="Menú principal de secciones"
      >
        <div className="sidebar-header">
          <span className="sidebar-title">{titulo}</span>
          <button
            type="button"
            className="sidebar-close-btn"
            onClick={onCerrarMovil}
            aria-label="Cerrar menú"
          >
            <IconClose size={18} />
          </button>
        </div>

        <nav className="sidebar-nav">
          {items.map((item) => {
            const activa = seccionActiva === item.id;
            return (
              <button
                key={item.id}
                type="button"
                className={`sidebar-item ${activa ? 'active' : ''}`}
                onClick={() => elegirSeccion(item.id)}
                aria-current={activa ? 'page' : undefined}
              >
                <span className="sidebar-item-left">
                  {item.icono}
                  <span>{item.etiqueta}</span>
                </span>
                {typeof item.contador === 'number' && (
                  <span className="sidebar-count">{item.contador}</span>
                )}
              </button>
            );
          })}
        </nav>
      </aside>
    </>
  );
}

export default Sidebar;
