import { IconShield, IconStethoscope, IconUser } from './Icons.jsx';

/**
 * Sección reutilizable "Mi perfil" para Paciente (tema índigo)
 * y Personal de Salud (tema violeta).
 */
function ProfileSection({ usuario, tema = 'paciente' }) {
  const esSalud = tema === 'salud';

  return (
    <div className="profile-section-grid">
      <section
        className={`profile-card ${esSalud ? 'salud-theme' : ''}`}
        aria-label="Información de perfil"
      >
        <span className="profile-role-pill">
          {esSalud ? <IconStethoscope size={14} /> : <IconUser size={14} />}
          <span>{esSalud ? 'PERSONAL DE SALUD' : 'PACIENTE ACTIVO'}</span>
        </span>
        <h3>{usuario.nombre}</h3>
        <ul className="profile-list">
          <li>
            <span>Documento</span>
            <strong>{usuario.idUsuario}</strong>
          </li>
          <li>
            <span>Usuario</span>
            <strong>{usuario.username}</strong>
          </li>
          <li>
            <span>Fecha de nacimiento</span>
            <strong>{usuario.fechaNacimiento || 'No registrada'}</strong>
          </li>
          <li>
            <span>Edad y género</span>
            <strong>
              {usuario.edad} años · {usuario.sexo}
            </strong>
          </li>
          <li>
            <span>Teléfono</span>
            <strong>{usuario.telefono}</strong>
          </li>
          <li>
            <span>Correo electrónico</span>
            <strong>{usuario.correo}</strong>
          </li>
          <li>
            <span>País</span>
            <strong>{usuario.pais}</strong>
          </li>
        </ul>
      </section>

      <section className="section-card">
        <h3 className="section-title">
          <IconShield size={18} />
          <span>Información de la Cuenta</span>
        </h3>
        <p className="section-subtitle" style={{ marginTop: '0.45rem' }}>
          {esSalud
            ? 'Tu cuenta tiene permisos de consulta y seguimiento preventivo sobre el historial de los pacientes registrados.'
            : 'Desde tu cuenta puedes registrar y consultar tus síntomas, hábitos saludables, alertas preventivas y recursos educativos.'}
        </p>

        <div className="academic-note" style={{ marginTop: '1.15rem' }}>
          <IconShield size={16} />
          <span>
            Prototipo académico local. Utiliza únicamente datos ficticios.
          </span>
        </div>
      </section>
    </div>
  );
}

export default ProfileSection;
