import { useCallback, useEffect, useState } from 'react';
import { listarAlertasPorUsuario } from '../services/alertaService.js';
import { listarContenidosEducativos } from '../services/contenidoService.js';
import {
  eliminarHabito,
  listarHabitosPorUsuario,
} from '../services/habitoService.js';
import {
  eliminarSintoma,
  listarSintomasPorUsuario,
} from '../services/sintomaService.js';
import AlertMessage from '../components/AlertMessage.jsx';
import AlertsList from '../components/AlertsList.jsx';
import ConfirmDialog from '../components/ConfirmDialog.jsx';
import EducationList from '../components/EducationList.jsx';
import Footer from '../components/Footer.jsx';
import HabitForm from '../components/HabitForm.jsx';
import HabitList from '../components/HabitList.jsx';
import {
  IconBell,
  IconBook,
  IconClipboard,
  IconHeart,
  IconHome,
  IconPulse,
  IconShield,
  IconUser,
} from '../components/Icons.jsx';
import MetricCard from '../components/MetricCard.jsx';
import Navbar from '../components/Navbar.jsx';
import ProfileSection from '../components/ProfileSection.jsx';
import Sidebar from '../components/Sidebar.jsx';
import SymptomForm from '../components/SymptomForm.jsx';
import SymptomTable from '../components/SymptomTable.jsx';

/**
 * Calcula la intensidad promedio (0.0 a 10.0) a partir de los síntomas del paciente.
 */
function calcularPromedioIntensidad(lista) {
  if (!lista || lista.length === 0) {
    return '0.0';
  }
  const suma = lista.reduce((acum, item) => acum + Number(item.intensidad || 0), 0);
  return (suma / lista.length).toFixed(1);
}

/**
 * Panel del Paciente organizado mediante menú lateral responsive:
 * - Inicio
 * - Mis síntomas (registrar, consultar y eliminar)
 * - Mis hábitos saludables (registrar, consultar y eliminar)
 * - Mis alertas (solo consulta de alertas existentes)
 * - Educación en salud
 * - Mi perfil
 */
function PacienteDashboardPage({ usuario, onCerrarSesion }) {
  const [seccionActiva, setSeccionActiva] = useState('inicio');
  const [menuMovilAbierto, setMenuMovilAbierto] = useState(false);

  const [sintomas, setSintomas] = useState([]);
  const [habitos, setHabitos] = useState([]);
  const [alertas, setAlertas] = useState([]);
  const [contenidos, setContenidos] = useState([]);

  const [cargando, setCargando] = useState(true);
  const [mensajeError, setMensajeError] = useState('');
  const [mensajeExito, setMensajeExito] = useState('');

  // Confirmación reutilizable para eliminar síntomas o hábitos
  const [elementoAEliminar, setElementoAEliminar] = useState(null);
  const [eliminando, setEliminando] = useState(false);

  const cargarDatosPaciente = useCallback(async () => {
    setCargando(true);
    setMensajeError('');
    try {
      const [listaSintomas, listaHabitos, listaAlertas, listaContenidos] =
        await Promise.all([
          listarSintomasPorUsuario(usuario.idUsuario),
          listarHabitosPorUsuario(usuario.idUsuario),
          listarAlertasPorUsuario(usuario.idUsuario),
          listarContenidosEducativos(),
        ]);

      setSintomas(listaSintomas);
      setHabitos(listaHabitos);
      setAlertas(listaAlertas);
      setContenidos(listaContenidos);
    } catch {
      setMensajeError(
        'No fue posible cargar la información de tu diario en este momento. Intenta actualizar nuevamente.'
      );
    } finally {
      setCargando(false);
    }
  }, [usuario.idUsuario]);

  useEffect(() => {
    cargarDatosPaciente();
  }, [cargarDatosPaciente]);

  function manejarSintomaCreado() {
    setMensajeExito('Síntoma registrado correctamente.');
    cargarDatosPaciente();
  }

  function manejarHabitoCreado() {
    setMensajeExito('Hábito saludable registrado correctamente.');
    cargarDatosPaciente();
  }

  async function confirmarEliminacion() {
    if (!elementoAEliminar) {
      return;
    }
    setEliminando(true);
    setMensajeError('');
    try {
      if (elementoAEliminar.tipo === 'sintoma') {
        await eliminarSintoma(elementoAEliminar.id);
      } else if (elementoAEliminar.tipo === 'habito') {
        await eliminarHabito(elementoAEliminar.id);
      }
      setElementoAEliminar(null);
      setMensajeExito('Registro eliminado correctamente.');
      await cargarDatosPaciente();
    } catch {
      setMensajeError(
        'No fue posible eliminar el registro seleccionado. Intenta nuevamente.'
      );
    } finally {
      setEliminando(false);
    }
  }

  const promedioIntensidad = calcularPromedioIntensidad(sintomas);

  const itemsMenu = [
    { id: 'inicio', etiqueta: 'Inicio', icono: <IconHome size={18} /> },
    {
      id: 'sintomas',
      etiqueta: 'Mis síntomas',
      icono: <IconClipboard size={18} />,
      contador: sintomas.length,
    },
    {
      id: 'habitos',
      etiqueta: 'Mis hábitos saludables',
      icono: <IconHeart size={18} />,
      contador: habitos.length,
    },
    {
      id: 'alertas',
      etiqueta: 'Mis alertas',
      icono: <IconBell size={18} />,
      contador: alertas.length,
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
        subtitulo="Diario Preventivo del Paciente"
        onCerrarSesion={onCerrarSesion}
        onAbrirMenu={() => setMenuMovilAbierto(true)}
      />

      <div className="dashboard-shell">
        <Sidebar
          titulo="Mi Espacio PyP"
          items={itemsMenu}
          seccionActiva={seccionActiva}
          onSeleccionar={setSeccionActiva}
          abiertoMovil={menuMovilAbierto}
          onCerrarMovil={() => setMenuMovilAbierto(false)}
          tema="paciente"
        />

        <main className="dashboard-content">
          <AlertMessage
            tipo="success"
            mensaje={mensajeExito}
            onCerrar={() => setMensajeExito('')}
          />
          <AlertMessage
            tipo="error"
            mensaje={mensajeError}
            onCerrar={() => setMensajeError('')}
          />

          {seccionActiva === 'inicio' && (
            <>
              <div className="page-intro">
                <div>
                  <h2>Hola, {usuario.nombre}</h2>
                  <p>
                    Registra tus síntomas y hábitos para llevar un seguimiento
                    preventivo de tu salud.
                  </p>
                </div>
                <button
                  type="button"
                  className="btn btn-secondary btn-sm"
                  onClick={cargarDatosPaciente}
                  disabled={cargando}
                >
                  {cargando ? 'Actualizando...' : 'Actualizar'}
                </button>
              </div>

              <section
                className="metrics-grid"
                aria-label="Indicadores de seguimiento del paciente"
              >
                <MetricCard
                  titulo="Síntomas Registrados"
                  valor={sintomas.length}
                  subtitulo="Total de registros"
                  tono="primary"
                  icono={<IconClipboard size={20} />}
                />
                <MetricCard
                  titulo="Intensidad Promedio"
                  valor={`${promedioIntensidad} / 10`}
                  subtitulo="Escala preventiva de 0 a 10"
                  tono="violet"
                  icono={<IconPulse size={20} />}
                />
                <MetricCard
                  titulo="Hábitos Saludables"
                  valor={habitos.length}
                  subtitulo="Rutinas preventivas activas"
                  tono="positive"
                  icono={<IconHeart size={20} />}
                />
                <MetricCard
                  titulo="Alertas Preventivas"
                  valor={alertas.length}
                  subtitulo="Avisos en tu historial"
                  tono={alertas.length > 0 ? 'warning' : 'mauve'}
                  icono={<IconBell size={20} />}
                />
              </section>

              <section className="section-card">
                <div className="section-header">
                  <div>
                    <h3 className="section-title">
                      <IconHome size={18} />
                      <span>Accesos Rápidos</span>
                    </h3>
                    <p className="section-subtitle">
                      Elige un módulo para continuar con tu seguimiento diario.
                    </p>
                  </div>
                </div>

                <div className="quick-actions-grid">
                  <button
                    type="button"
                    className="quick-action-card"
                    onClick={() => setSeccionActiva('sintomas')}
                  >
                    <strong>
                      <IconClipboard size={17} /> Mis síntomas
                    </strong>
                    <span>Registra cómo te sientes y consulta tu evolución.</span>
                  </button>
                  <button
                    type="button"
                    className="quick-action-card"
                    onClick={() => setSeccionActiva('habitos')}
                  >
                    <strong>
                      <IconHeart size={17} /> Mis hábitos saludables
                    </strong>
                    <span>Lleva el control de tus rutinas de autocuidado.</span>
                  </button>
                  <button
                    type="button"
                    className="quick-action-card"
                    onClick={() => setSeccionActiva('alertas')}
                  >
                    <strong>
                      <IconBell size={17} /> Mis alertas
                    </strong>
                    <span>Revisa los recordatorios preventivos disponibles.</span>
                  </button>
                  <button
                    type="button"
                    className="quick-action-card"
                    onClick={() => setSeccionActiva('educacion')}
                  >
                    <strong>
                      <IconBook size={17} /> Educación en salud
                    </strong>
                    <span>Explora guías de promoción y prevención.</span>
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

          {seccionActiva === 'sintomas' && (
            <>
              <div className="page-intro">
                <div>
                  <h2>Mis Síntomas</h2>
                  <p>
                    Registra tus síntomas para llevar un seguimiento de tu salud.
                  </p>
                </div>
              </div>

              <SymptomForm
                idUsuario={usuario.idUsuario}
                titulo="Registrar Nuevo Síntoma"
                subtitulo="Registra tus síntomas para llevar un seguimiento de tu salud."
                textoBoton="Guardar Síntoma"
                onSintomaCreado={manejarSintomaCreado}
              />

              <SymptomTable
                sintomas={sintomas}
                cargando={cargando}
                titulo="Historial de Síntomas"
                subtitulo="Registros ordenados del más reciente al más antiguo."
                textoVacio="Todavía no has registrado síntomas. Usa el formulario superior para agregar tu primer registro."
                permitirEliminar={true}
                onSolicitarEliminar={(item) =>
                  setElementoAEliminar({
                    tipo: 'sintoma',
                    id: item.idSintoma,
                    etiqueta: `${item.sintoma} (${item.fecha})`,
                  })
                }
              />
            </>
          )}

          {seccionActiva === 'habitos' && (
            <>
              <div className="page-intro">
                <div>
                  <h2>Mis Hábitos Saludables</h2>
                  <p>
                    Registra y mantén presentes tus hábitos diarios de prevención.
                  </p>
                </div>
              </div>

              <HabitForm
                idUsuario={usuario.idUsuario}
                onHabitoCreado={manejarHabitoCreado}
              />

              <HabitList
                habitos={habitos}
                cargando={cargando}
                titulo="Mis Hábitos Saludables"
                subtitulo="Rutinas preventivas registradas en tu diario."
                textoVacio="Aún no has registrado hábitos saludables. Agrega el primero con el formulario superior."
                permitirEliminar={true}
                onSolicitarEliminar={(item) =>
                  setElementoAEliminar({
                    tipo: 'habito',
                    id: item.idHabito,
                    etiqueta: item.habito,
                  })
                }
              />
            </>
          )}

          {seccionActiva === 'alertas' && (
            <>
              <div className="page-intro">
                <div>
                  <h2>Mis Alertas</h2>
                  <p>
                    Consulta las alertas preventivas asociadas a tu seguimiento.
                  </p>
                </div>
              </div>
              <AlertsList alertas={alertas} cargando={cargando} />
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
              <EducationList contenidos={contenidos} cargando={cargando} />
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
              <ProfileSection usuario={usuario} tema="paciente" />
            </>
          )}
        </main>
      </div>

      <ConfirmDialog
        abierto={Boolean(elementoAEliminar)}
        titulo="Confirmar eliminación"
        mensaje={
          elementoAEliminar
            ? `¿Deseas eliminar "${elementoAEliminar.etiqueta}"? Esta acción no se puede deshacer.`
            : ''
        }
        cargando={eliminando}
        onConfirmar={confirmarEliminacion}
        onCancelar={() => setElementoAEliminar(null)}
      />

      <Footer />
    </>
  );
}

export default PacienteDashboardPage;
