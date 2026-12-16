import { useCallback, useEffect, useState } from 'react';
import { listarContenidosEducativos } from '../services/contenidoService.js';
import { listarHabitosPorUsuario } from '../services/habitoService.js';
import {
  listarSintomasPorUsuario,
  listarTodosLosSintomas,
} from '../services/sintomaService.js';
import { listarTodosLosUsuarios } from '../services/usuarioService.js';
import AlertMessage from '../components/AlertMessage.jsx';
import EducationList from '../components/EducationList.jsx';
import Footer from '../components/Footer.jsx';
import HabitList from '../components/HabitList.jsx';
import {
  IconBook,
  IconClipboard,
  IconHeart,
  IconHome,
  IconPulse,
  IconSearch,
  IconShield,
  IconStethoscope,
  IconUser,
  IconUsers,
} from '../components/Icons.jsx';
import MetricCard from '../components/MetricCard.jsx';
import Navbar from '../components/Navbar.jsx';
import ProfileSection from '../components/ProfileSection.jsx';
import Sidebar from '../components/Sidebar.jsx';
import SymptomTable from '../components/SymptomTable.jsx';

/**
 * Calcula el promedio de intensidad (0.0 a 10.0) del paciente seleccionado.
 */
function calcularPromedio(lista) {
  if (!lista || lista.length === 0) {
    return '0.0';
  }
  const suma = lista.reduce((acum, item) => acum + Number(item.intensidad || 0), 0);
  return (suma / lista.length).toFixed(1);
}

/**
 * Panel del Personal de Salud organizado mediante menú lateral responsive:
 * - Inicio
 * - Pacientes
 * - Consulta de síntomas (solo lectura)
 * - Consulta de hábitos (solo lectura)
 * - Educación en salud
 * - Mi perfil
 *
 * Reglas de negocio y limitación académica documentada:
 * El personal de salud cumple un rol estrictamente de consulta y seguimiento
 * preventivo: no registra, edita ni elimina síntomas ni hábitos de pacientes,
 * ni emite alertas. Esta restricción se aplica actualmente en el front-end;
 * la autorización efectiva por rol en el backend queda pendiente para fases posteriores.
 */
function SaludDashboardPage({ usuario, onCerrarSesion }) {
  const [seccionActiva, setSeccionActiva] = useState('inicio');
  const [menuMovilAbierto, setMenuMovilAbierto] = useState(false);

  const [usuarios, setUsuarios] = useState([]);
  const [totalSintomasGlobales, setTotalSintomasGlobales] = useState(0);
  const [contenidos, setContenidos] = useState([]);

  const [busqueda, setBusqueda] = useState('');
  const [pacienteSeleccionado, setPacienteSeleccionado] = useState(null);
  const [sintomasPaciente, setSintomasPaciente] = useState([]);
  const [habitosPaciente, setHabitosPaciente] = useState([]);

  const [cargandoPanel, setCargandoPanel] = useState(true);
  const [cargandoDetalle, setCargandoDetalle] = useState(false);
  const [mensajeError, setMensajeError] = useState('');

  const cargarDetallePaciente = useCallback(async (idPaciente) => {
    if (!idPaciente) {
      setSintomasPaciente([]);
      setHabitosPaciente([]);
      return;
    }
    setCargandoDetalle(true);
    try {
      const [listaSintomas, listaHabitos] = await Promise.all([
        listarSintomasPorUsuario(idPaciente),
        listarHabitosPorUsuario(idPaciente),
      ]);
      setSintomasPaciente(listaSintomas);
      setHabitosPaciente(listaHabitos);
    } catch {
      setMensajeError(
        'No fue posible consultar el seguimiento del paciente seleccionado.'
      );
    } finally {
      setCargandoDetalle(false);
    }
  }, []);

  const cargarDatosGenerales = useCallback(async () => {
    setCargandoPanel(true);
    setMensajeError('');
    try {
      const [listaUsuarios, listaSintomas, listaContenidos] = await Promise.all([
        listarTodosLosUsuarios(),
        listarTodosLosSintomas(),
        listarContenidosEducativos(),
      ]);

      setUsuarios(listaUsuarios);
      setTotalSintomasGlobales(listaSintomas.length);
      setContenidos(listaContenidos);

      const soloPacientes = listaUsuarios.filter(
        (u) => u.tipoUsuario === 'PACIENTE'
      );

      setPacienteSeleccionado((prevSeleccionado) => {
        if (prevSeleccionado) {
          const vigente = soloPacientes.find(
            (p) => p.idUsuario === prevSeleccionado.idUsuario
          );
          if (vigente) {
            return vigente;
          }
        }
        return soloPacientes.length > 0 ? soloPacientes[0] : null;
      });
    } catch {
      setMensajeError(
        'No fue posible cargar la información del panel. Intenta actualizar nuevamente.'
      );
    } finally {
      setCargandoPanel(false);
    }
  }, []);

  useEffect(() => {
    cargarDatosGenerales();
  }, [cargarDatosGenerales]);

  useEffect(() => {
    if (pacienteSeleccionado?.idUsuario) {
      cargarDetallePaciente(pacienteSeleccionado.idUsuario);
    } else {
      setSintomasPaciente([]);
      setHabitosPaciente([]);
    }
  }, [pacienteSeleccionado, cargarDetallePaciente]);

  const pacientes = usuarios.filter((u) => u.tipoUsuario === 'PACIENTE');
  const totalSalud = usuarios.filter(
    (u) => u.tipoUsuario === 'PERSONAL_SALUD'
  ).length;

  const termino = busqueda.trim().toLowerCase();
  const pacientesFiltrados = pacientes.filter(
    (p) =>
      !termino ||
      p.nombre.toLowerCase().includes(termino) ||
      p.idUsuario.toLowerCase().includes(termino)
  );

  function seleccionarPacientePorId(id) {
    const encontrado = pacientes.find((p) => p.idUsuario === id) || null;
    setPacienteSeleccionado(encontrado);
  }

  const itemsMenu = [
    { id: 'inicio', etiqueta: 'Inicio', icono: <IconHome size={18} /> },
    {
      id: 'pacientes',
      etiqueta: 'Pacientes',
      icono: <IconUsers size={18} />,
      contador: pacientes.length,
    },
    {
      id: 'sintomas',
      etiqueta: 'Consulta de síntomas',
      icono: <IconClipboard size={18} />,
      contador: sintomasPaciente.length,
    },
    {
      id: 'habitos',
      etiqueta: 'Consulta de hábitos',
      icono: <IconHeart size={18} />,
      contador: habitosPaciente.length,
    },
    {
      id: 'educacion',
      etiqueta: 'Educación en salud',
      icono: <IconBook size={18} />,
    },
    { id: 'perfil', etiqueta: 'Mi perfil', icono: <IconUser size={18} /> },
  ];

  return (
    <>
      <Navbar
        usuario={usuario}
        subtitulo="Seguimiento Preventivo — Personal de Salud"
        onCerrarSesion={onCerrarSesion}
        onAbrirMenu={() => setMenuMovilAbierto(true)}
      />

      <div className="dashboard-shell">
        <Sidebar
          titulo="Panel de Salud"
          items={itemsMenu}
          seccionActiva={seccionActiva}
          onSeleccionar={setSeccionActiva}
          abiertoMovil={menuMovilAbierto}
          onCerrarMovil={() => setMenuMovilAbierto(false)}
          tema="salud"
        />

        <main className="dashboard-content">
          <AlertMessage
            tipo="error"
            mensaje={mensajeError}
            onCerrar={() => setMensajeError('')}
          />

          {seccionActiva === 'inicio' && (
            <>
              <div className="page-intro">
                <div>
                  <h2>Bienvenido, {usuario.nombre}</h2>
                  <p>
                    Consulta el seguimiento preventivo, síntomas y hábitos de los
                    pacientes registrados.
                  </p>
                </div>
                <button
                  type="button"
                  className="btn btn-secondary btn-sm"
                  onClick={cargarDatosGenerales}
                  disabled={cargandoPanel}
                >
                  {cargandoPanel ? 'Actualizando...' : 'Actualizar'}
                </button>
              </div>

              <section className="metrics-grid" aria-label="Indicadores generales">
                <MetricCard
                  titulo="Total de Usuarios"
                  valor={usuarios.length}
                  subtitulo="Cuentas registradas"
                  tono="primary"
                  icono={<IconUsers size={20} />}
                />
                <MetricCard
                  titulo="Pacientes Activos"
                  valor={pacientes.length}
                  subtitulo="En seguimiento preventivo"
                  tono="mauve"
                  icono={<IconPulse size={20} />}
                />
                <MetricCard
                  titulo="Personal de Salud"
                  valor={totalSalud}
                  subtitulo="Profesionales registrados"
                  tono="violet"
                  icono={<IconStethoscope size={20} />}
                />
                <MetricCard
                  titulo="Total de Registros"
                  valor={totalSintomasGlobales}
                  subtitulo="Síntomas en seguimiento"
                  tono="primary"
                  icono={<IconClipboard size={20} />}
                />
              </section>

              <section className="section-card">
                <div className="section-header">
                  <div>
                    <h3 className="section-title">
                      <IconStethoscope size={18} />
                      <span>Módulos de Consulta y Seguimiento</span>
                    </h3>
                    <p className="section-subtitle">
                      Selecciona una opción para revisar la información preventiva
                      de los pacientes.
                    </p>
                  </div>
                </div>

                <div className="quick-actions-grid">
                  <button
                    type="button"
                    className="quick-action-card"
                    onClick={() => setSeccionActiva('pacientes')}
                  >
                    <strong>
                      <IconUsers size={17} /> Pacientes
                    </strong>
                    <span>Busca y selecciona un paciente para su seguimiento.</span>
                  </button>
                  <button
                    type="button"
                    className="quick-action-card"
                    onClick={() => setSeccionActiva('sintomas')}
                  >
                    <strong>
                      <IconClipboard size={17} /> Consulta de síntomas
                    </strong>
                    <span>Revisa el historial de síntomas del paciente.</span>
                  </button>
                  <button
                    type="button"
                    className="quick-action-card"
                    onClick={() => setSeccionActiva('habitos')}
                  >
                    <strong>
                      <IconHeart size={17} /> Consulta de hábitos
                    </strong>
                    <span>Conoce los hábitos saludables registrados.</span>
                  </button>
                  <button
                    type="button"
                    className="quick-action-card"
                    onClick={() => setSeccionActiva('educacion')}
                  >
                    <strong>
                      <IconBook size={17} /> Educación en salud
                    </strong>
                    <span>Consulta el material educativo preventivo.</span>
                  </button>
                </div>

                <div className="academic-note">
                  <IconShield size={16} />
                  <span>
                    Prototipo académico local. Utiliza únicamente datos ficticios.
                  </span>
                </div>
              </section>
            </>
          )}

          {seccionActiva === 'pacientes' && (
            <>
              <div className="page-intro">
                <div>
                  <h2>Pacientes</h2>
                  <p>
                    Busca y selecciona un paciente para consultar su historial de
                    síntomas y hábitos saludables.
                  </p>
                </div>
              </div>

              <section className="section-card">
                <div className="search-input-wrap">
                  <IconSearch size={16} />
                  <input
                    type="search"
                    className="form-control"
                    value={busqueda}
                    onChange={(e) => setBusqueda(e.target.value)}
                    placeholder="Buscar por nombre o documento..."
                    aria-label="Buscar paciente por nombre o documento"
                  />
                </div>

                {cargandoPanel ? (
                  <div className="loading-state" role="status">
                    <div className="spinner" />
                    <p>Cargando pacientes...</p>
                  </div>
                ) : pacientesFiltrados.length === 0 ? (
                  <div className="empty-state">
                    <h4>Sin resultados</h4>
                    <p>No se encontraron pacientes con ese criterio de búsqueda.</p>
                  </div>
                ) : (
                  <div className="patient-list">
                    {pacientesFiltrados.map((p) => {
                      const activo =
                        pacienteSeleccionado?.idUsuario === p.idUsuario;
                      return (
                        <button
                          key={p.idUsuario}
                          type="button"
                          className={`patient-item-btn ${activo ? 'active' : ''}`}
                          onClick={() => setPacienteSeleccionado(p)}
                          aria-pressed={activo}
                        >
                          <div>
                            <span className="patient-item-name">{p.nombre}</span>
                            <span className="patient-item-meta">
                              Documento: {p.idUsuario} · {p.edad} años · {p.correo}
                            </span>
                          </div>
                          <span className="badge badge-salud">
                            {activo ? 'Seleccionado' : 'Seleccionar'}
                          </span>
                        </button>
                      );
                    })}
                  </div>
                )}

                {pacienteSeleccionado && (
                  <div
                    className="selected-patient-banner"
                    style={{ marginTop: '1.25rem', marginBottom: 0 }}
                  >
                    <div>
                      <h3>Paciente seleccionado: {pacienteSeleccionado.nombre}</h3>
                      <p>
                        Documento: <strong>{pacienteSeleccionado.idUsuario}</strong>{' '}
                        · Edad: <strong>{pacienteSeleccionado.edad} años</strong> ·
                        Intensidad promedio:{' '}
                        <strong>{calcularPromedio(sintomasPaciente)} / 10</strong>
                      </p>
                    </div>
                    <div style={{ display: 'flex', gap: '0.5rem', flexWrap: 'wrap' }}>
                      <button
                        type="button"
                        className="btn btn-violet btn-sm"
                        onClick={() => setSeccionActiva('sintomas')}
                      >
                        Ver síntomas
                      </button>
                      <button
                        type="button"
                        className="btn btn-secondary btn-sm"
                        onClick={() => setSeccionActiva('habitos')}
                      >
                        Ver hábitos
                      </button>
                    </div>
                  </div>
                )}
              </section>
            </>
          )}

          {seccionActiva === 'sintomas' && (
            <>
              <div className="page-intro">
                <div>
                  <h2>Consulta de Síntomas</h2>
                  <p>Consulta el historial de síntomas del paciente.</p>
                </div>
              </div>

              {pacientes.length > 0 && (
                <div className="patient-picker-bar">
                  <label htmlFor="selector-paciente-sintomas">
                    Paciente en seguimiento:
                  </label>
                  <select
                    id="selector-paciente-sintomas"
                    className="form-control"
                    value={pacienteSeleccionado?.idUsuario || ''}
                    onChange={(e) => seleccionarPacientePorId(e.target.value)}
                  >
                    {pacientes.map((p) => (
                      <option key={p.idUsuario} value={p.idUsuario}>
                        {p.nombre} (Doc: {p.idUsuario})
                      </option>
                    ))}
                  </select>
                </div>
              )}

              {pacienteSeleccionado ? (
                <>
                  <section className="selected-patient-banner">
                    <div>
                      <h3>{pacienteSeleccionado.nombre}</h3>
                      <p>
                        Documento: <strong>{pacienteSeleccionado.idUsuario}</strong>{' '}
                        · Edad: <strong>{pacienteSeleccionado.edad} años</strong> ·
                        Intensidad promedio:{' '}
                        <strong>{calcularPromedio(sintomasPaciente)} / 10</strong>
                      </p>
                    </div>
                    <span className="badge badge-salud">Solo consulta</span>
                  </section>

                  <SymptomTable
                    sintomas={sintomasPaciente}
                    cargando={cargandoDetalle}
                    titulo={`Historial de Síntomas — ${pacienteSeleccionado.nombre}`}
                    subtitulo="Consulta el historial de síntomas del paciente."
                    textoVacio="Este paciente aún no tiene síntomas registrados en su diario."
                    permitirEliminar={false}
                  />
                </>
              ) : (
                <section className="section-card">
                  <div className="empty-state">
                    <h4>No hay pacientes registrados</h4>
                    <p>Cuando existan pacientes podrás consultar aquí su historial.</p>
                  </div>
                </section>
              )}
            </>
          )}

          {seccionActiva === 'habitos' && (
            <>
              <div className="page-intro">
                <div>
                  <h2>Consulta de Hábitos</h2>
                  <p>Consulta los hábitos saludables registrados por el paciente.</p>
                </div>
              </div>

              {pacientes.length > 0 && (
                <div className="patient-picker-bar">
                  <label htmlFor="selector-paciente-habitos">
                    Paciente en seguimiento:
                  </label>
                  <select
                    id="selector-paciente-habitos"
                    className="form-control"
                    value={pacienteSeleccionado?.idUsuario || ''}
                    onChange={(e) => seleccionarPacientePorId(e.target.value)}
                  >
                    {pacientes.map((p) => (
                      <option key={p.idUsuario} value={p.idUsuario}>
                        {p.nombre} (Doc: {p.idUsuario})
                      </option>
                    ))}
                  </select>
                </div>
              )}

              {pacienteSeleccionado ? (
                <HabitList
                  habitos={habitosPaciente}
                  cargando={cargandoDetalle}
                  titulo={`Hábitos Saludables — ${pacienteSeleccionado.nombre}`}
                  subtitulo="Consulta de rutinas preventivas registradas por el paciente."
                  textoVacio="Este paciente aún no ha registrado hábitos saludables."
                  permitirEliminar={false}
                />
              ) : (
                <section className="section-card">
                  <div className="empty-state">
                    <h4>No hay pacientes registrados</h4>
                    <p>Cuando existan pacientes podrás consultar aquí sus hábitos.</p>
                  </div>
                </section>
              )}
            </>
          )}

          {seccionActiva === 'educacion' && (
            <>
              <div className="page-intro">
                <div>
                  <h2>Educación en Salud</h2>
                  <p>
                    Material informativo orientado a la promoción y prevención.
                  </p>
                </div>
              </div>
              <EducationList contenidos={contenidos} cargando={cargandoPanel} />
            </>
          )}

          {seccionActiva === 'perfil' && (
            <>
              <div className="page-intro">
                <div>
                  <h2>Mi Perfil</h2>
                  <p>Información personal registrada en tu cuenta.</p>
                </div>
              </div>
              <ProfileSection usuario={usuario} tema="salud" />
            </>
          )}
        </main>
      </div>

      <Footer />
    </>
  );
}

export default SaludDashboardPage;
