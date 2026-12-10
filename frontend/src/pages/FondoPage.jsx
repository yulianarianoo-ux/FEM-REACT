/**
 * PARA QUÉ SIRVE ESTE COMPONENTE (FondoPage.jsx):
 * Es la pantalla del Módulo 3.2: Fondo de Empleados (Afiliación y Ahorro: RF-05, RF-06 y RF-07).
 *
 * QUÉ HACE:
 * 1. RF-05: Permite afiliar a un empleado activo al fondo registrando fecha de afiliación y aporte mensual.
 * 2. RF-06: Permite registrar los aportes mensuales y actualiza automáticamente el saldo de ahorro.
 * 3. RF-07: Lista todos los afiliados con su saldo y abre el modal Estado de Cuenta (ahorro y préstamos).
 */

// Importa React y useState para manejar estados locales del formulario y del modal
import React, { useState } from 'react';
// Importa el puente HTTP femApi y el formateador de pesos colombianos formatCOP
import { femApi, formatCOP } from '../api/femApi';
// Importa la alerta de confirmación para afiliaciones y aportes
import { confirmarAccion } from '../utils/alerts';

// Componente principal de la pestaña "Fondo y Ahorro"
export default function FondoPage({ empleados, afiliaciones, onRefresh, onNotify }) {

  // RF-05: Estados del formulario de afiliación (empleado seleccionado, fecha de hoy y aporte inicial)
  const [idEmpleado, setIdEmpleado] = useState('');
  const [fechaAfiliacion, setFechaAfiliacion] = useState(new Date().toISOString().slice(0, 10));
  const [aporteMensual, setAporteMensual] = useState('250000');

  // RF-06: Estados del formulario de registro de aporte (afiliación, período YYYY-MM, monto opcional y nota)
  const [aporteAfiliacionId, setAporteAfiliacionId] = useState('');
  const [periodo, setPeriodo] = useState(new Date().toISOString().slice(0, 7));
  const [montoAporte, setMontoAporte] = useState('');
  const [observacion, setObservacion] = useState('Aporte mensual al fondo FEM');

  // RF-07: Si es null el modal está cerrado; si tiene datos muestra el Estado de Cuenta del afiliado
  const [estadoCuenta, setEstadoCuenta] = useState(null);

  // RF-05: Filtra solo empleados activos que todavía NO están afiliados al fondo
  const noAfiliados = empleados.filter(
    (e) => e.activo && !afiliaciones.some((a) => a.idEmpleado === e.idEmpleado)
  );

  // RF-05: Envía la afiliación al backend (POST /api/fondo/afiliaciones) y recarga la lista
  const handleAfiliar = async (e) => {
    e.preventDefault(); // Evita recarga de la página
    const emp = noAfiliados.find((x) => String(x.idEmpleado) === String(idEmpleado));
    const ok = await confirmarAccion({
      title: '¿Confirmar afiliación al fondo?',
      text: emp
        ? `${emp.nombres} ${emp.apellidos} con aporte mensual de ${formatCOP(aporteMensual)}.`
        : `Aporte mensual pactado: ${formatCOP(aporteMensual)}.`,
      confirmText: 'Sí, afiliar',
      cancelText: 'Cancelar',
      icon: 'question',
    });
    if (!ok) return;
    try {
      await femApi.afiliarEmpleado({
        idEmpleado: Number(idEmpleado), // Convierte ID a número
        fechaAfiliacion, // Fecha YYYY-MM-DD
        aporteMensual: Number(aporteMensual), // Convierte aporte a número
      });
      setIdEmpleado(''); // Limpia el selector de empleado
      onNotify('success', 'Empleado afiliado al fondo FEM correctamente.');
      await onRefresh(); // Refresca los datos globales desde App.jsx
    } catch (err) {
      onNotify('error', err.message);
    }
  };

  // RF-06: Envía el aporte mensual al backend (POST /api/fondo/aportes) para sumar al saldo
  const handleRegistrarAporte = async (e) => {
    e.preventDefault(); // Evita recarga de la página
    const af = afiliaciones.find((x) => String(x.idAfiliacion) === String(aporteAfiliacionId));
    const valor = montoAporte ? Number(montoAporte) : af?.aporteMensual || 0;
    const ok = await confirmarAccion({
      title: '¿Registrar aporte mensual?',
      text: `${af ? af.empleadoNombre : 'Afiliado'} · Período ${periodo} · Valor ${formatCOP(valor)}.`,
      confirmText: 'Sí, registrar',
      cancelText: 'Cancelar',
      icon: 'question',
    });
    if (!ok) return;
    try {
      await femApi.registrarAporte({
        idAfiliacion: Number(aporteAfiliacionId), // ID de la afiliación
        periodo, // Período YYYY-MM
        monto: montoAporte ? Number(montoAporte) : null, // Si está vacío, Java usa el aporte pactado
        observacion, // Descripción del aporte
      });
      setMontoAporte(''); // Limpia el campo de monto opcional
      onNotify('success', 'Aporte registrado y saldo de ahorro actualizado.');
      await onRefresh(); // Refresca para mostrar el nuevo saldo de ahorro en la tabla
    } catch (err) {
      onNotify('error', err.message);
    }
  };

  // RF-07: Consulta al backend el estado de cuenta (GET /api/fondo/estado-cuenta/{idEmpleado}) y abre el modal
  const verEstadoCuenta = async (empId) => {
    try {
      const data = await femApi.estadoCuenta(empId);
      setEstadoCuenta(data); // Guarda empleado, afiliación, aportes y préstamos en estadoCuenta
    } catch (err) {
      onNotify('error', err.message);
    }
  };

  // Renderizado JSX de las tarjetas RF-05, RF-06, la tabla RF-07 y el modal Estado de Cuenta
  return (
    <div>

      {/* Cuadrícula superior con 2 formularios lado a lado: Afiliar (RF-05) y Registrar Aporte (RF-06) */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(340px, 1fr))', gap: '20px' }}>
        {/* TARJETA 1 (RF-05): Afiliar Empleado al Fondo */}
        <div className="card">
          <div className="card-header">
            <h3 className="card-title">Afiliar Empleado al Fondo (RF-05)</h3>
          </div>
          {/* Al enviar ejecuta handleAfiliar */}
          <form onSubmit={handleAfiliar}>
            <div className="form-grid">
              {/* Selector con empleados activos que aún no pertenecen al fondo */}
              <div className="field">
                <label>Empleado Activo No Afiliado</label>
                <select required value={idEmpleado} onChange={(e) => setIdEmpleado(e.target.value)}>
                  <option value="">Seleccione...</option>
                  {noAfiliados.map((e) => (
                    <option key={e.idEmpleado} value={e.idEmpleado}>
                      {e.nombres} {e.apellidos} ({e.documento})
                    </option>
                  ))}
                </select>
              </div>
              {/* Fecha de afiliación */}
              <div className="field">
                <label>Fecha de Afiliación</label>
                <input type="date" required value={fechaAfiliacion} onChange={(e) => setFechaAfiliacion(e.target.value)} />
              </div>
              {/* Aporte mensual pactado */}
              <div className="field">
                <label>Aporte Mensual Pactado</label>
                <input type="number" required value={aporteMensual} onChange={(e) => setAporteMensual(e.target.value)} />
              </div>
            </div>
            <div style={{ marginTop: '14px' }}>
              <button className="btn btn-primary" type="submit">+ Afiliar al Fondo</button>
            </div>
          </form>
        </div>

        {/* TARJETA 2 (RF-06): Registrar Aporte Mensual */}
        <div className="card">
          <div className="card-header">
            <h3 className="card-title">Registrar Aporte Mensual (RF-06)</h3>
          </div>
          {/* Al enviar ejecuta handleRegistrarAporte */}
          <form onSubmit={handleRegistrarAporte}>
            <div className="form-grid">
              {/* Selector con todos los afiliados actuales */}
              <div className="field">
                <label>Afiliado</label>
                <select required value={aporteAfiliacionId} onChange={(e) => setAporteAfiliacionId(e.target.value)}>
                  <option value="">Seleccione...</option>
                  {afiliaciones.map((a) => (
                    <option key={a.idAfiliacion} value={a.idAfiliacion}>
                      {a.empleadoNombre} (Pactado: {formatCOP(a.aporteMensual)})
                    </option>
                  ))}
                </select>
              </div>
              {/* Período contable (ej. 2026-12) */}
              <div className="field">
                <label>Período (YYYY-MM)</label>
                <input required value={periodo} onChange={(e) => setPeriodo(e.target.value)} />
              </div>
              {/* Valor opcional; si se deja vacío usa el aporte mensual pactado */}
              <div className="field">
                <label>Valor (opcional, usa pactado)</label>
                <input type="number" value={montoAporte} onChange={(e) => setMontoAporte(e.target.value)} placeholder="Usar aporte pactado" />
              </div>
              {/* Observación del aporte */}
              <div className="field">
                <label>Observación</label>
                <input value={observacion} onChange={(e) => setObservacion(e.target.value)} />
              </div>
            </div>
            <div style={{ marginTop: '14px' }}>
              <button className="btn btn-primary" type="submit">+ Registrar Aporte</button>
            </div>
          </form>
        </div>
      </div>

      {/* TARJETA 3 (RF-07): Tabla de afiliados con su saldo de ahorro y botón para consultar Estado de Cuenta */}
      <div className="card">
        <div className="card-header">
          <h3 className="card-title">Afiliados y Saldos de Ahorro (RF-07)</h3>
        </div>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Documento</th>
                <th>Afiliado</th>
                <th>Fecha Afiliación</th>
                <th>Aporte Mensual</th>
                <th>Saldo de Ahorro</th>
                <th>Estado de Cuenta</th>
              </tr>
            </thead>
            <tbody>
              {/* Recorre las afiliaciones y muestra cada fila con su saldo formateado */}
              {afiliaciones.map((a) => (
                <tr key={a.idAfiliacion}>
                  <td>{a.empleadoDocumento}</td>
                  <td><strong>{a.empleadoNombre}</strong></td>
                  <td>{a.fechaAfiliacion}</td>
                  <td>{formatCOP(a.aporteMensual)}</td>
                  <td><strong style={{ color: '#059669' }}>{formatCOP(a.saldoAhorro)}</strong></td>
                  <td>
                    {/* Al hacer clic consulta al backend el estado de cuenta del empleado */}
                    <button className="btn btn-secondary btn-sm" onClick={() => verEstadoCuenta(a.idEmpleado)}>
                      Ver Estado de Cuenta (RF-07)
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* MODAL (RF-07): Solo se renderiza cuando estadoCuenta tiene información cargada */}
      {estadoCuenta && (
        <div className="modal-backdrop">
          <div className="modal-box" style={{ maxWidth: '780px' }}>
            <div className="card-header" style={{ alignItems: 'flex-start', borderBottom: '1px solid #e2e8f0', paddingBottom: '14px', marginBottom: '18px' }}>
              <div>
                <div style={{ display: 'flex', alignItems: 'center', gap: '8px', flexWrap: 'wrap' }}>
                  <h3 className="card-title" style={{ margin: 0 }}>
                    Estado de Cuenta: {estadoCuenta.empleado.nombres} {estadoCuenta.empleado.apellidos}
                  </h3>
                  <span className="badge badge-sky">RF-07</span>
                </div>
                <small style={{ color: '#64748b' }}>
                  C.C. {estadoCuenta.empleado.documento} · Afiliado desde {estadoCuenta.afiliacion.fechaAfiliacion}
                </small>
              </div>
              <button className="btn btn-secondary btn-sm" onClick={() => setEstadoCuenta(null)}>Cerrar</button>
            </div>

            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: '14px', marginBottom: '20px' }}>
              <div style={{ padding: '16px', borderRadius: '14px', background: 'linear-gradient(135deg, #ecfdf5, #f0fdf4)', border: '1px solid #bbf7d0' }}>
                <div style={{ fontSize: '11.5px', fontWeight: 700, color: '#047857', textTransform: 'uppercase', letterSpacing: '0.04em' }}>
                  Saldo Total Ahorro
                </div>
                <div style={{ fontSize: '22px', fontWeight: 800, color: '#059669', marginTop: '6px' }}>
                  {formatCOP(estadoCuenta.afiliacion.saldoAhorro)}
                </div>
              </div>
              <div style={{ padding: '16px', borderRadius: '14px', background: 'linear-gradient(135deg, #f8fafc, #f1f5f9)', border: '1px solid #cbd5e1' }}>
                <div style={{ fontSize: '11.5px', fontWeight: 700, color: '#475569', textTransform: 'uppercase', letterSpacing: '0.04em' }}>
                  Aporte Mensual Pactado
                </div>
                <div style={{ fontSize: '22px', fontWeight: 800, color: '#0f172a', marginTop: '6px' }}>
                  {formatCOP(estadoCuenta.afiliacion.aporteMensual)}
                </div>
              </div>
              <div style={{ padding: '16px', borderRadius: '14px', background: 'linear-gradient(135deg, #eff6ff, #f0f9ff)', border: '1px solid #bae6fd' }}>
                <div style={{ fontSize: '11.5px', fontWeight: 700, color: '#0369a1', textTransform: 'uppercase', letterSpacing: '0.04em' }}>
                  Préstamos Registrados
                </div>
                <div style={{ fontSize: '22px', fontWeight: 800, color: '#0284c7', marginTop: '6px' }}>
                  {estadoCuenta.prestamos.length}
                </div>
              </div>
            </div>

            <h4 style={{ marginBottom: '8px', fontSize: '14px', color: '#0f172a' }}>Últimos Aportes (RF-06)</h4>
            <div className="table-wrap" style={{ marginBottom: '18px' }}>
              <table>
                <thead>
                  <tr><th>Período</th><th>Fecha</th><th>Valor</th><th>Observación</th></tr>
                </thead>
                <tbody>
                  {estadoCuenta.aportes.length > 0 ? (
                    estadoCuenta.aportes.map((ap) => (
                      <tr key={ap.idAporte}>
                        <td><strong>{ap.periodo}</strong></td>
                        <td>{ap.fechaAporte}</td>
                        <td><strong style={{ color: '#059669' }}>{formatCOP(ap.monto)}</strong></td>
                        <td>{ap.observacion}</td>
                      </tr>
                    ))
                  ) : (
                    <tr>
                      <td colSpan={4} style={{ textAlign: 'center', color: '#64748b', padding: '14px' }}>
                        Aún no hay aportes registrados para este afiliado.
                      </td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>

            <h4 style={{ marginBottom: '8px', fontSize: '14px', color: '#0f172a' }}>Préstamos del Afiliado (RF-07)</h4>
            <div className="table-wrap">
              <table>
                <thead>
                  <tr><th>ID</th><th>Tipo</th><th>Monto</th><th>Cuota</th><th>Estado</th></tr>
                </thead>
                <tbody>
                  {estadoCuenta.prestamos.length > 0 ? (
                    estadoCuenta.prestamos.map((p) => (
                      <tr key={p.idPrestamo}>
                        <td><strong>#{p.idPrestamo}</strong></td>
                        <td>{p.tipoNombre}</td>
                        <td>{formatCOP(p.monto)}</td>
                        <td>{formatCOP(p.cuotaMensual)}</td>
                        <td><span className="badge badge-sky">{p.estado.toUpperCase()}</span></td>
                      </tr>
                    ))
                  ) : (
                    <tr>
                      <td colSpan={5} style={{ textAlign: 'center', color: '#64748b', padding: '14px' }}>
                        No tiene préstamos registrados actualmente.
                      </td>
                    </tr>
                  )}
                </tbody>
              </table>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
