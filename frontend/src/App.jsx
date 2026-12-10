/**
 * PARA QUÉ SIRVE ESTE COMPONENTE (App.jsx):
 * Es el componente raíz (principal) que controla toda la interfaz de React.
 *
 * QUÉ HACE:
 * 1. Mantiene los estados globales de la aplicación (cargos, empleados, afiliaciones, préstamos, etc.).
 * 2. Al abrir la página, llama automáticamente al backend Java (cargarTodo) para traer todos los datos.
 * 3. Controla la navegación entre las 5 pestañas del menú y muestra alertas de éxito o error.
 */

// Importa React y los hooks: useState (estado), useEffect (al iniciar) y useCallback (memorizar funciones)
import React, { useState, useEffect, useCallback } from 'react';

// Importa el puente HTTP que hace fetch al backend Java
import { femApi } from './api/femApi';

// Importa las alertas visuales (SweetAlert) para éxito y error
import { mostrarError, mostrarExito } from './utils/alerts';

// Importa cada pantalla/módulo de la aplicación
import InicioPage from './pages/InicioPage';
import EmpleadosPage from './pages/EmpleadosPage';
import FondoPage from './pages/FondoPage';
import PrestamosPage from './pages/PrestamosPage';
import NominaReportesPage from './pages/NominaReportesPage';

// Arreglo que define las 5 pestañas del menú superior
const TABS = [
  { id: 'inicio', label: 'Inicio' },
  { id: 'empleados', label: 'Empleados y Firmas' },
  { id: 'fondo', label: 'Fondo y Ahorro' },
  { id: 'prestamos', label: 'Préstamos y OTP' },
  { id: 'nomina', label: 'Nómina y Reportes' },
];

// 2. COMPONENTE RAÍZ DE REACT: maneja las pestañas, el estado global y carga los datos iniciales del backend
export default function App() {

  // Guarda qué pestaña está activa actualmente (por defecto 'inicio')
  const [tab, setTab] = useState('inicio');

  // Estados globales que guardan los arreglos recibidos desde el backend Java
  const [cargos, setCargos] = useState([]);
  const [empleados, setEmpleados] = useState([]);
  const [afiliaciones, setAfiliaciones] = useState([]);
  const [tipos, setTipos] = useState([]);
  const [prestamos, setPrestamos] = useState([]);
  const [actualizaciones, setActualizaciones] = useState([]);

  // Estado para el banner de notificación superior
  const [notice, setNotice] = useState(null);

  // Función centralizada para mostrar alertas de éxito o error al usuario
  const notify = useCallback((type, text) => {
    setNotice({ type, text });
    if (type === 'error') {
      mostrarError('Atención', text);
    } else {
      mostrarExito('¡Operación exitosa!', text);
    }

    // Oculta el banner superior automáticamente después de 7 segundos
    setTimeout(() => setNotice(null), 7000);
  }, []);

  // Carga inicial paralela desde el backend Java usando femApi.js
  const cargarTodo = useCallback(async () => {
    try {
      // Promise.all ejecuta todas las peticiones GET al mismo tiempo
      const [c, e, a, t, p, act] = await Promise.all([
        femApi.listarCargos(),
        femApi.listarEmpleados('', true),
        femApi.listarAfiliaciones(),
        femApi.listarTiposPrestamo(),
        femApi.listarPrestamos(),
        femApi.listarActualizaciones(),
      ]);
      // Guarda cada respuesta JSON en su respectivo estado de React
      setCargos(c);
      setEmpleados(e);
      setAfiliaciones(a);
      setTipos(t);
      setPrestamos(p);
      setActualizaciones(act);
    } catch (err) {
      // Si el backend Java no responde o hay error de BD, muestra el error en pantalla
      notify('error', `Error conectando con el backend Java: ${err.message}`);
    }
  }, [notify]);

  // useEffect ejecuta cargarTodo() automáticamente una sola vez al montar App
  useEffect(() => {
    cargarTodo();
  }, [cargarTodo]);

  return (
    <div className="app-shell">

      <header className="top-navbar">
        <div className="brand" style={{ cursor: 'pointer' }} onClick={() => setTab('inicio')}>
          <div className="brand-logo">FEM</div>
          <div>
            <div className="brand-title">Fondo de Empleados FEM</div>
            <div className="brand-sub">SENA CIMM · ADSO</div>
          </div>
        </div>

        <nav className="nav-list">
          {TABS.map((item) => (
            <button
              key={item.id}
              className={`nav-btn ${tab === item.id ? 'active' : ''}`}
              onClick={() => setTab(item.id)}
            >
              {item.label}
            </button>
          ))}
        </nav>

        <div className="nav-right">
          <span className="team-pill">Santiago y Esmeralda</span>
          <button className="btn btn-secondary btn-sm" onClick={cargarTodo}>
            ↻ Actualizar
          </button>
        </div>
      </header>

      <main className="main-area">

        {tab !== 'inicio' && (
          <div className="topbar">
            <div>
              <h1 className="page-title">{TABS.find((t) => t.id === tab)?.label}</h1>
              <p className="page-subtitle">
                Gestión integral del Fondo de Empleados FEM — Préstamos, nómina y firma OTP WhatsApp
              </p>
            </div>
          </div>
        )}

        {notice && (
          <div className={`alert ${notice.type === 'error' ? 'alert-error' : 'alert-success'}`}>
            <span>{notice.text}</span>
            <button className="btn btn-sm btn-secondary" onClick={() => setNotice(null)}>
              ✕
            </button>
          </div>
        )}

        {tab === 'inicio' && (
          <InicioPage
            empleados={empleados}
            afiliaciones={afiliaciones}
            prestamos={prestamos}
            tipos={tipos}
            onNavigate={setTab}
          />
        )}

        {/* Renderizado condicional: si la pestaña activa es 'empleados', muestra EmpleadosPage (RF-01..RF-04) */}
        {tab === 'empleados' && (
          <EmpleadosPage
            cargos={cargos} // Pasa el catálogo de cargos (RF-02)
            empleados={empleados} // Pasa la lista de empleados (RF-03)
            actualizaciones={actualizaciones} // Pasa el historial de firmas OTP (RF-13..RF-16)
            onRefresh={cargarTodo} // Callback para recargar datos tras guardar/inactivar
            onNotify={notify} // Callback para mostrar alertas
          />
        )}

        {tab === 'fondo' && (
          <FondoPage
            empleados={empleados}
            afiliaciones={afiliaciones}
            onRefresh={cargarTodo}
            onNotify={notify}
          />
        )}

        {tab === 'prestamos' && (
          <PrestamosPage
            empleados={empleados}
            afiliaciones={afiliaciones}
            tipos={tipos}
            prestamos={prestamos}
            onRefresh={cargarTodo}
            onNotify={notify}
          />
        )}

        {tab === 'nomina' && <NominaReportesPage onNotify={notify} />}
      </main>

      <footer className="app-footer">
        <strong>Fondo de Empleados FEM</strong> · SENA CIMM — Regional Boyacá · Tecnólogo ADSO · Santiago y Esmeralda
      </footer>
    </div>
  );
}
