import React, { useState } from 'react';
import { formatCOP } from '../api/femApi';

const REQUISITOS_RF = [
  { id: 'RF-01', modulo: '3.1 Empleados y cargos', desc: 'Registrar un empleado con sus datos personales: documento, nombres, apellidos, celular, correo, dirección y fecha de nacimiento.', prioridad: 'Obligatorio', sesion: 1, tab: 'empleados' },
  { id: 'RF-02', modulo: '3.1 Empleados y cargos', desc: 'Asignar a cada empleado un cargo y un salario.', prioridad: 'Obligatorio', sesion: 1, tab: 'empleados' },
  { id: 'RF-03', modulo: '3.1 Empleados y cargos', desc: 'Listar, buscar (por documento o apellido) y editar los empleados.', prioridad: 'Obligatorio', sesion: 1, tab: 'empleados' },
  { id: 'RF-04', modulo: '3.1 Empleados y cargos', desc: 'Inactivar un empleado (borrado lógico).', prioridad: 'Obligatorio', sesion: 1, tab: 'empleados' },
  { id: 'RF-05', modulo: '3.2 Fondo (afiliación y ahorro)', desc: 'Afiliar a un empleado al fondo, registrando la fecha de afiliación y el aporte mensual.', prioridad: 'Obligatorio', sesion: 2, tab: 'fondo' },
  { id: 'RF-06', modulo: '3.2 Fondo (afiliación y ahorro)', desc: 'Registrar los aportes mensuales y actualizar el saldo de ahorro del afiliado.', prioridad: 'Obligatorio', sesion: 2, tab: 'fondo' },
  { id: 'RF-07', modulo: '3.2 Fondo (afiliación y ahorro)', desc: 'Consultar el estado de cuenta del afiliado (saldo de ahorro y préstamos vigentes).', prioridad: 'Deseable', sesion: 2, tab: 'fondo' },
  { id: 'RF-08', modulo: '3.3 Préstamos', desc: 'Parametrizar los tipos de préstamo: vehículo, libre destinación, educativo y libranza, con monto máximo, plazo máximo y tasa de interés.', prioridad: 'Obligatorio', sesion: 2, tab: 'prestamos' },
  { id: 'RF-09', modulo: '3.3 Préstamos', desc: 'Solicitar un préstamo para un afiliado (tipo, monto y plazo); el sistema calcula la cuota mensual.', prioridad: 'Obligatorio', sesion: 3, tab: 'prestamos' },
  { id: 'RF-10', modulo: '3.3 Préstamos', desc: 'Validar la capacidad de endeudamiento antes de aprobar (la cuota no puede superar el límite del salario).', prioridad: 'Obligatorio', sesion: 3, tab: 'prestamos' },
  { id: 'RF-11', modulo: '3.3 Préstamos', desc: 'Generar y mostrar el plan de pagos (tabla de amortización) del préstamo.', prioridad: 'Obligatorio', sesion: 3, tab: 'prestamos' },
  { id: 'RF-12', modulo: '3.3 Préstamos', desc: 'Marcar el préstamo para descuento por nómina (libranza).', prioridad: 'Obligatorio', sesion: 3, tab: 'prestamos' },
  { id: 'RF-13', modulo: '3.4 Actualización con WhatsApp', desc: 'La persona responsable del fondo edita los datos de un empleado; el cambio queda «pendiente de firma».', prioridad: 'Obligatorio', sesion: 4, tab: 'empleados' },
  { id: 'RF-14', modulo: '3.4 Actualización con WhatsApp', desc: 'El sistema genera un código (OTP) y lo envía por WhatsApp al celular del empleado.', prioridad: 'Obligatorio', sesion: 4, tab: 'empleados' },
  { id: 'RF-15', modulo: '3.4 Actualización con WhatsApp', desc: 'El empleado ingresa el código para firmar; solo entonces el cambio queda aplicado.', prioridad: 'Obligatorio', sesion: 4, tab: 'empleados' },
  { id: 'RF-16', modulo: '3.4 Actualización con WhatsApp', desc: 'Registrar la firma: código usado, fecha y hora, y estado (pendiente/firmado).', prioridad: 'Obligatorio', sesion: 4, tab: 'empleados' },
  { id: 'RF-17', modulo: '3.5 Firma de documentos y PDF', desc: 'Generar el documento del préstamo (pagaré/contrato) con sus datos, el plan de pagos y el bloque de firmas.', prioridad: 'Obligatorio', sesion: 4, tab: 'prestamos' },
  { id: 'RF-18', modulo: '3.5 Firma de documentos y PDF', desc: 'Enviar por WhatsApp un código al empleado para que firme el documento.', prioridad: 'Obligatorio', sesion: 4, tab: 'prestamos' },
  { id: 'RF-19', modulo: '3.5 Firma de documentos y PDF', desc: 'Enviar por WhatsApp un código a la gerente para que firme el mismo documento.', prioridad: 'Obligatorio', sesion: 4, tab: 'prestamos' },
  { id: 'RF-20', modulo: '3.5 Firma de documentos y PDF', desc: 'El préstamo solo queda APROBADO cuando el documento tiene las DOS firmas (empleado y gerente).', prioridad: 'Obligatorio', sesion: 4, tab: 'prestamos' },
  { id: 'RF-24', modulo: '3.5 Firma de documentos y PDF', desc: 'Exportar el documento del préstamo, ya firmado por el empleado y la gerente, como archivo PDF (con el bloque de firmas: nombre, fecha/hora y código con que firmó cada uno).', prioridad: 'Obligatorio', sesion: 4, tab: 'prestamos' },
  { id: 'RF-21', modulo: '3.6 Descuentos nómina y reportes', desc: 'Generar los descuentos por nómina de un período: aporte al fondo + cuota de los préstamos aprobados.', prioridad: 'Obligatorio', sesion: 5, tab: 'nomina' },
  { id: 'RF-22', modulo: '3.6 Descuentos nómina y reportes', desc: 'Reporte de descuentos por empleado y total recaudado en el período.', prioridad: 'Obligatorio', sesion: 5, tab: 'nomina' },
  { id: 'RF-23', modulo: '3.6 Descuentos nómina y reportes', desc: 'Reporte de préstamos por tipo y estado (solicitado, aprobado, en pago, pagado).', prioridad: 'Deseable', sesion: 5, tab: 'nomina' },
];

const LINE_IMAGES = {
  Vehiculo: '/images/prestamo-vehiculo.jpg',
  Educativo: '/images/prestamo-educativo.jpg',
  Libre: '/images/prestamo-libre.jpg',
  Libranza: '/images/prestamo-libre.jpg',
};

const APP_OPTIONS = [
  {
    tag: 'RF-01 .. RF-04',
    title: 'Empleados y Cargos',
    desc: 'Gestión completa del talento humano con validaciones de unicidad y borrado lógico.',
    bullets: ['Documento y celular únicos (RN-01)', 'Búsqueda por cédula o apellido'],
    tab: 'empleados',
    btn: 'Ir a Empleados',
    bg: 'linear-gradient(135deg, #e0f2fe, #bae6fd)',
    accent: 'linear-gradient(90deg, #0284c7, #38bdf8)',
    glow: 'rgba(2, 132, 199, 0.10)',
    icon: '👥',
  },
  {
    tag: 'RF-13 .. RF-16 · RN-07',
    title: 'Actualización con Firma WhatsApp',
    desc: 'Cada cambio en datos del empleado requiere autorización digital mediante código OTP.',
    bullets: ['OTP 6 dígitos vigente 10 min', 'Reenvío automático tras 3 fallos'],
    tab: 'empleados',
    btn: 'Actualizar con OTP',
    bg: 'linear-gradient(135deg, #dcfce7, #bbf7d0)',
    accent: 'linear-gradient(90deg, #16a34a, #4ade80)',
    glow: 'rgba(22, 163, 74, 0.10)',
    icon: '📲',
  },
  {
    tag: 'RF-05 .. RF-07',
    title: 'Afiliación, Aportes y Estado de Cuenta',
    desc: 'Control del ahorro mensual de cada afiliado y consulta inmediata de su estado de cuenta.',
    bullets: ['Actualización automática de saldo', 'Historial de aportes y créditos'],
    tab: 'fondo',
    btn: 'Ir al Fondo',
    bg: 'linear-gradient(135deg, #ecfdf5, #a7f3d0)',
    accent: 'linear-gradient(90deg, #059669, #34d399)',
    glow: 'rgba(5, 150, 105, 0.10)',
    icon: '🏦',
  },
  {
    tag: 'RF-08 .. RF-12 · RN-03..05',
    title: 'Préstamos y Amortización Francesa',
    desc: 'Simulación de cuota fija, control de topes por línea y capacidad de endeudamiento.',
    bullets: ['Límite del 50% del salario (RN-05)', 'Plan de pagos mes a mes y libranza'],
    tab: 'prestamos',
    btn: 'Solicitar Préstamo',
    bg: 'linear-gradient(135deg, #fef3c7, #fde68a)',
    accent: 'linear-gradient(90deg, #d97706, #fbbf24)',
    glow: 'rgba(217, 119, 6, 0.10)',
    icon: '💳',
  },
  {
    tag: 'RF-17 .. RF-20, RF-24 · RN-08',
    title: 'Doble Firma Digital y Pagaré PDF',
    desc: 'Aprobación segura con doble OTP WhatsApp y generación del documento legal en PDF.',
    bullets: ['Firma Empleado + Firma Gerente', 'Exportación de pagaré firmado en PDF'],
    tab: 'prestamos',
    btn: 'Firmar / Exportar PDF',
    bg: 'linear-gradient(135deg, #ede9fe, #ddd6fe)',
    accent: 'linear-gradient(90deg, #7c3aed, #a78bfa)',
    glow: 'rgba(124, 58, 237, 0.10)',
    icon: '📄',
  },
  {
    tag: 'RF-21 .. RF-23 · RN-09',
    title: 'Descuentos por Nómina y Reportes',
    desc: 'Liquidación mensual de descuentos por libranza y reportes gerenciales de cartera.',
    bullets: ['Solo préstamos aprobados (RN-09)', 'Consolidado por empleado y tipo'],
    tab: 'nomina',
    btn: 'Ir a Nómina y Reportes',
    bg: 'linear-gradient(135deg, #ffe4e6, #fecdd3)',
    accent: 'linear-gradient(90deg, #e11d48, #fb7185)',
    glow: 'rgba(225, 29, 72, 0.10)',
    icon: '📊',
  },
];

export default function InicioPage({ empleados, afiliaciones, prestamos, tipos, onNavigate }) {

  const [filtroRf, setFiltroRf] = useState('TODOS');
  const requisitosFiltrados = REQUISITOS_RF.filter((r) => filtroRf === 'TODOS' || r.prioridad === filtroRf);

  const activos = empleados.filter((e) => e.activo).length;
  const totalAhorro = afiliaciones.reduce((acc, a) => acc + Number(a.saldoAhorro || 0), 0);
  const prestamosAprobados = prestamos.filter((p) => ['aprobado', 'en_pago'].includes(p.estado));
  const carteraActiva = prestamosAprobados.reduce((acc, p) => acc + Number(p.monto || 0), 0);

  return (
    <div>

      <div className="hero-card">
        <img src="/images/hero-fem.jpg" alt="Equipo Fondo de Empleados FEM" />
        <div className="hero-overlay">
          <div>
            <span className="hero-badge">✦ SENA CIMM · ADSO · Fondo de Empleados FEM</span>
            <h2>Ahorro, Crédito y Firma Digital por WhatsApp</h2>
            <p>
              Plataforma integral para gestionar afiliados, calcular cuotas con amortización francesa,
              validar capacidad de endeudamiento (50%), firmar pagarés con doble OTP WhatsApp y liquidar
              descuentos por nómina.
            </p>
          </div>
          <div style={{ display: 'flex', gap: '10px', flexWrap: 'wrap' }}>
            <button className="btn btn-primary" onClick={() => onNavigate('prestamos')}>
              + Solicitar Préstamo
            </button>
            <button className="btn btn-secondary" onClick={() => onNavigate('empleados')}>
              Gestionar Empleados
            </button>
          </div>
        </div>
      </div>

      <div className="kpi-grid">
        <div className="kpi-card">
          <div>
            <div className="kpi-label">Empleados Activos</div>
            <div className="kpi-value">{activos}</div>
            <div className="kpi-note">Base laboral vigente</div>
          </div>
          <div className="kpi-icon" style={{ background: '#e0f2fe', fontSize: '22px' }}>👥</div>
        </div>
        <div className="kpi-card">
          <div>
            <div className="kpi-label">Afiliados al Fondo</div>
            <div className="kpi-value">{afiliaciones.length}</div>
            <div className="kpi-note">Ahorro mensual activo</div>
          </div>
          <div className="kpi-icon" style={{ background: '#ecfdf5', fontSize: '22px' }}>🏦</div>
        </div>
        <div className="kpi-card">
          <div>
            <div className="kpi-label">Saldo Total de Ahorro</div>
            <div className="kpi-value">{formatCOP(totalAhorro)}</div>
            <div className="kpi-note">Capital acumulado FEM</div>
          </div>
          <div className="kpi-icon" style={{ background: '#fef3c7', fontSize: '22px' }}>💰</div>
        </div>
        <div className="kpi-card">
          <div>
            <div className="kpi-label">Cartera Aprobada / En Pago</div>
            <div className="kpi-value">{formatCOP(carteraActiva)}</div>
            <div className="kpi-note">{prestamosAprobados.length} créditos con doble firma</div>
          </div>
          <div className="kpi-icon" style={{ background: '#ede9fe', fontSize: '22px' }}>📑</div>
        </div>
      </div>

      <div className="card">
        <div className="card-header">
          <h3 className="card-title">Todas las Opciones de la Aplicación FEM</h3>
          <span className="badge badge-sky">Acceso rápido a cada módulo</span>
        </div>
        <div className="options-grid">
          {APP_OPTIONS.map((opt) => (
            <div
              className="option-card"
              key={opt.title}
              style={{ '--opt-accent': opt.accent, '--opt-glow': opt.glow }}
            >
              <div className="option-head">
                <div className="option-icon" style={{ background: opt.bg, fontSize: '22px' }}>
                  {opt.icon}
                </div>
                <span className="option-tag">{opt.tag}</span>
              </div>
              <h4>{opt.title}</h4>
              <p>{opt.desc}</p>
              <ul className="option-bullets">
                {opt.bullets.map((b) => (
                  <li key={b}>
                    <span style={{ color: '#059669' }}>✓</span> {b}
                  </li>
                ))}
              </ul>
              <button
                className="btn btn-primary btn-sm option-btn"
                onClick={() => onNavigate(opt.tab)}
              >
                <span>{opt.btn}</span>
                <span className="option-arrow">→</span>
              </button>
            </div>
          ))}
        </div>
      </div>

      <div className="card">
        <div className="card-header">
          <h3 className="card-title">Líneas de Crédito FEM Parametrizadas</h3>
          <button className="btn btn-secondary btn-sm" onClick={() => onNavigate('prestamos')}>
            Ir a Préstamos →
          </button>
        </div>
        <div className="credit-grid">
          {tipos.map((t) => (
            <div className="credit-card" key={t.idTipo}>
              <div className="credit-img-wrap">
                <img
                  src={LINE_IMAGES[t.nombre] || '/images/prestamo-libre.jpg'}
                  alt={`Crédito ${t.nombre}`}
                />
                <span className="credit-rate-float">{t.tasa}% mes</span>
              </div>
              <div className="credit-body">
                <h3>{t.nombre}</h3>
                <div className="credit-meta">
                  <span>Monto máximo: <strong>{formatCOP(t.montoMax)}</strong></span>
                  <span>Plazo máximo: <strong>{t.plazoMax} meses</strong></span>
                </div>
                <button
                  className="btn btn-primary btn-sm"
                  style={{ marginTop: 'auto' }}
                  onClick={() => onNavigate('prestamos')}
                >
                  Simular y Solicitar
                </button>
              </div>
            </div>
          ))}
        </div>
      </div>
      <div className="card">
        <div className="card-header">
          <div>
            <h3 className="card-title">Guía Completa de Requisitos Funcionales (RF-01 a RF-24)</h3>
            <small style={{ color: '#64748b' }}>
              Cada requisito cuenta con su funcionalidad implementada y acceso directo al módulo
            </small>
          </div>
          <div style={{ display: 'flex', gap: '8px', flexWrap: 'wrap' }}>
            {['TODOS', 'Obligatorio', 'Deseable'].map((f) => (
              <button
                key={f}
                className={`btn btn-sm ${filtroRf === f ? 'btn-primary' : 'btn-secondary'}`}
                onClick={() => setFiltroRf(f)}
              >
                {f === 'TODOS' ? `Todos (${REQUISITOS_RF.length})` : f}
              </button>
            ))}
          </div>
        </div>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Módulo</th>
                <th>Descripción del Requisito</th>
                <th>Prioridad</th>
                <th>Sesión</th>
                <th>Estado</th>
                <th>Acceso</th>
              </tr>
            </thead>
            <tbody>
              {requisitosFiltrados.map((rf) => (
                <tr key={rf.id}>
                  <td><span className="badge badge-sky">{rf.id}</span></td>
                  <td><small style={{ fontWeight: 700, color: '#334155' }}>{rf.modulo}</small></td>
                  <td>{rf.desc}</td>
                  <td>
                    <span className={`badge ${rf.prioridad === 'Obligatorio' ? 'badge-amber' : 'badge-sky'}`}>
                      {rf.prioridad}
                    </span>
                  </td>
                  <td style={{ textAlign: 'center' }}>{rf.sesion}</td>
                  <td><span className="badge badge-green">Cumplido ✓</span></td>
                  <td>
                    <button className="btn btn-primary btn-sm" onClick={() => onNavigate(rf.tab)}>
                      Ir →
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
