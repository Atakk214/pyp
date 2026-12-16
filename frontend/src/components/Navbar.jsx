import { IconLogout, IconMenu, IconPulse, IconUser } from './Icons.jsx';

/**
 * Barra de navegación superior reutilizable (equivalente al Header de AA4-EV02).
 * Incluye botón de menú móvil para desplegar el Sidebar responsive.
 */
function Navbar({ usuario, subtitulo, onCerrarSesion, onAbrirMenu }) {
  const etiquetaRol =
    usuario?.tipoUsuario === 'PERSONAL_SALUD' ? 'Personal de Salud' : 'Paciente';

  return (
    <header className="navbar">
      <div className="navbar-inner">
        <div className="navbar-left">
          {onAbrirMenu && (
            <button
              type="button"
              className="btn-menu-toggle"
              onClick={onAbrirMenu}
              aria-label="Abrir menú de navegación"
            >
              <IconMenu size={20} />
            </button>
          )}
          <div className="navbar-brand">
            <div className="navbar-logo-icon">
              <IconPulse size={22} />
            </div>
            <div className="navbar-brand-text">
              <h1>Sistema PyP</h1>
              <span>{subtitulo}</span>
            </div>
          </div>
        </div>

        <nav className="navbar-actions" aria-label="Acciones de sesión">
          {usuario && (
            <div className="navbar-user-chip">
              <IconUser size={16} />
              <span>{usuario.nombre}</span>
              <span className="navbar-role-tag">{etiquetaRol}</span>
            </div>
          )}

          <button
            type="button"
            className="btn-navbar-logout"
            onClick={onCerrarSesion}
          >
            <IconLogout size={16} />
            <span>Cerrar Sesión</span>
          </button>
        </nav>
      </div>
    </header>
  );
}

export default Navbar;
