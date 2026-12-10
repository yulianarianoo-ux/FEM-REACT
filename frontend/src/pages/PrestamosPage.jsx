/**
 * PARA QUÉ SIRVE ESTE COMPONENTE (PrestamosPage.jsx):
 * Es la pantalla del Módulo 3.3 (Préstamos y Amortización: RF-08 a RF-12) y Módulo 3.5 (Doble Firma OTP y PDF: RF-17..RF-20, RF-24).
 *
 * QUÉ HACE:
 * 1. RF-08: Muestra y permite configurar los 4 tipos de préstamo (monto máximo, plazo máximo, tasa).
 * 2. RF-09 y RF-10: Simula la cuota mensual en vivo, calcula el porcentaje de endeudamiento (límite 50%) y solicita el préstamo.
 * 3. RF-11: Abre el modal con la tabla de amortización (plan de pagos cuota por cuota).
 * 4. RF-12: Permite activar o desactivar la marca de descuento por nómina (libranza) en cada crédito.
 * 5. RF-17..RF-20 y RF-24: Gestiona la doble firma OTP (empleado + gerente) y la descarga del pagaré en PDF.
 */

// Importa React, useState (estados locales) y useEffect (simular cuota automáticamente al cambiar datos)
import React, { useState, useEffect } from 'react';
// Importa el puente HTTP femApi y el formateador de pesos colombianos formatCOP
import { femApi, formatCOP } from '../api/femApi';
// Importa la alerta de confirmación para cambios de libranza
import { confirmarAccion } from '../utils/alerts';

// Componente principal de la pestaña "Préstamos y OTP"
export default function PrestamosPage({ empleados, afiliaciones, tipos, prestamos, onRefresh, onNotify }) {

  // RF-09: Estados del formulario de solicitud de préstamo
  const [idEmpleado, setIdEmpleado] = useState(''); // Empleado solicitante
  const [idTipo, setIdTipo] = useState(''); // Línea de crédito elegida
  const [monto, setMonto] = useState('5000000'); // Monto solicitado
  const [plazoMeses, setPlazoMeses] = useState('12'); // Plazo en meses
  const [descuentaNomina, setDescuentaNomina] = useState(true); // RF-12: Marca inicial de libranza
  const [cuotaEstimada, setCuotaEstimada] = useState(null); // Cuota calculada en vivo por el backend

  // Estados para modales: plan de pagos (RF-11), doble firma OTP (RF-17..20) y edición de tipo (RF-08)
  const [planModal, setPlanModal] = useState(null);
  const [firmasModal, setFirmasModal] = useState(null);
  const [otpInput, setOtpInput] = useState('');
  const [otpSimulado, setOtpSimulado] = useState(null);
  const [firmanteActivo, setFirmanteActivo] = useState('empleado');
  const [editTipo, setEditTipo] = useState(null);
  const [busy, setBusy] = useState(false); // Evita doble envío

  // Busca los objetos completos del tipo de préstamo, empleado y afiliación seleccionados
  const tipoSeleccionado = tipos.find((t) => String(t.idTipo) === String(idTipo));
  const empSeleccionado = empleados.find((e) => String(e.idEmpleado) === String(idEmpleado));
  const afSeleccionada = afiliaciones.find((a) => String(a.idEmpleado) === String(idEmpleado));

  // RF-09: Cada vez que cambian tipo, monto o plazo, simula la cuota mensual llamando al backend
  useEffect(() => {
    if (tipoSeleccionado && Number(monto) > 0 && Number(plazoMeses) > 0) {
      femApi
        .simularCuota({ monto: Number(monto), tasa: tipoSeleccionado.tasa, plazoMeses: Number(plazoMeses) })
        .then((r) => setCuotaEstimada(r.cuotaMensual)) // Guarda la cuota devuelta por Java
        .catch(() => setCuotaEstimada(null));
    } else {
      setCuotaEstimada(null);
    }
  }, [idTipo, monto, plazoMeses, tipoSeleccionado]);

  // RF-09, RF-10 y RF-11: Envía la solicitud de préstamo al backend (POST /api/prestamos)
  const handleSolicitar = async (e) => {
    e.preventDefault(); // Evita recarga de página
    const ok = await confirmarAccion({
      title: '¿Confirmar solicitud de préstamo?',
      text: `${empSeleccionado ? `${empSeleccionado.nombres} ${empSeleccionado.apellidos}` : 'Afiliado'} · ${formatCOP(monto)} a ${plazoMeses} meses.`,
      confirmText: 'Sí, solicitar',
      cancelText: 'Cancelar',
      icon: 'question',
    });
    if (!ok) return;
    setBusy(true);
    try {
      await femApi.solicitarPrestamo({
        idEmpleado: Number(idEmpleado), // ID del empleado
        idTipo: Number(idTipo), // ID de la línea de crédito
        monto: Number(monto), // Monto solicitado
        plazoMeses: Number(plazoMeses), // Plazo en meses
        descuentaNomina, // RF-12: Marca de libranza
      });
      onNotify('success', 'Préstamo solicitado y tabla de amortización generada. Pendiente de doble firma OTP.');
      await onRefresh(); // Recarga la lista de préstamos
    } catch (err) {
      // Si supera topes (RF-08) o capacidad del 50% (RF-10), muestra el error del backend
      onNotify('error', err.message);
    } finally {
      setBusy(false);
    }
  };

  // RF-11: Consulta la tabla de amortización (GET /api/prestamos/{id}/plan-pagos) y abre el modal
  const verPlan = async (prestamo) => {
    try {
      const plan = await femApi.obtenerPlanPagos(prestamo.idPrestamo);
      setPlanModal({ prestamo, plan });
    } catch (err) {
      onNotify('error', err.message);
    }
  };

  const abrirFirmas = async (prestamo) => {
    try {
      const firmas = await femApi.listarFirmasDocumento('prestamo', prestamo.idPrestamo);
      setOtpSimulado(null);
      setOtpInput('');

      const empOk = firmas.some((f) => f.firmante === 'empleado' && f.estado === 'firmado');
      setFirmanteActivo(empOk ? 'gerente' : 'empleado');
      setFirmasModal({ prestamo, firmas });
    } catch (err) {
      onNotify('error', err.message);
    }
  };

  const enviarOtp = async (firmante) => {
    setBusy(true);
    try {
      const resp = await femApi.enviarOtpPrestamo(firmasModal.prestamo.idPrestamo, firmante);
      setFirmanteActivo(firmante);
      setOtpSimulado(resp);
      setOtpInput('');
      const firmas = await femApi.listarFirmasDocumento('prestamo', firmasModal.prestamo.idPrestamo);
      setFirmasModal((prev) => ({ ...prev, firmas }));
      onNotify('success', `Código OTP enviado por WhatsApp a ${resp.destinatario} (${firmante}).`);
    } catch (err) {
      onNotify('error', err.message);
    } finally {
      setBusy(false);
    }
  };

  const confirmarFirma = async (e) => {
    e.preventDefault();
    setBusy(true);
    try {
      const resp = await femApi.firmarPrestamo(firmasModal.prestamo.idPrestamo, firmanteActivo, otpInput);
      const firmas = await femApi.listarFirmasDocumento('prestamo', firmasModal.prestamo.idPrestamo);
      setFirmasModal((prev) => ({ ...prev, firmas }));

      if (resp.reenviado) {
        setOtpSimulado(resp);
        setOtpInput('');
        onNotify('error', resp.mensaje);
      } else {
        setOtpInput('');
        setOtpSimulado(null);
        onNotify('success', resp.mensaje);
        await onRefresh();
        if (resp.prestamoAprobado) {
          setFirmasModal(null);
        } else {
          setFirmanteActivo('gerente');
        }
      }
    } catch (err) {
      onNotify('error', err.message);
    } finally {
      setBusy(false);
    }
  };

  // RF-12: Activa o desactiva el descuento por nómina (libranza) previa confirmación
  const toggleLibranza = async (p) => {
    const ok = await confirmarAccion({
      title: p.descuentaNomina ? '¿Desactivar libranza?' : '¿Activar libranza?',
      text: `Préstamo #${p.idPrestamo} de ${p.empleadoNombre}`,
      confirmText: 'Sí, cambiar',
      cancelText: 'Cancelar',
      icon: 'question',
    });
    if (!ok) return;

    try {
      await femApi.marcarLibranza(p.idPrestamo, !p.descuentaNomina);
      onNotify('success', `Libranza ${!p.descuentaNomina ? 'activada' : 'desactivada'} para préstamo #${p.idPrestamo}.`);
      await onRefresh();
    } catch (err) {
      onNotify('error', err.message);
    }
  };

  // RF-08: Guarda los nuevos topes (monto máximo, plazo máximo y tasa) del tipo de préstamo editado
  const guardarParamTipo = async (e) => {
    e.preventDefault();
    const ok = await confirmarAccion({
      title: `¿Guardar parámetros de ${editTipo.nombre}?`,
      text: `Monto máx: ${formatCOP(editTipo.montoMax)} · Plazo máx: ${editTipo.plazoMax} meses · Tasa: ${editTipo.tasa}%`,
      confirmText: 'Sí, actualizar',
      cancelText: 'Cancelar',
      icon: 'question',
    });
    if (!ok) return;
    try {
      await femApi.actualizarTipoPrestamo(editTipo.idTipo, {
        montoMax: Number(editTipo.montoMax),
        plazoMax: Number(editTipo.plazoMax),
        tasa: Number(editTipo.tasa),
      });
      setEditTipo(null);
      onNotify('success', 'Parámetros del tipo de préstamo actualizados.');
      await onRefresh();
    } catch (err) {
      onNotify('error', err.message);
    }
  };

  // RF-10: Calcula en vivo el porcentaje de endeudamiento (aporte + cuotas vigentes + cuota nueva vs 50% salario)
  const cuotasVigentesEmp = empSeleccionado
    ? prestamos
        .filter((p) => p.idEmpleado === empSeleccionado.idEmpleado && ['solicitado', 'aprobado', 'en_pago'].includes(p.estado))
        .reduce((acc, p) => acc + Number(p.cuotaMensual || 0), 0)
    : 0;
  const compromisoTotal = (afSeleccionada ? Number(afSeleccionada.aporteMensual) : 0) + cuotasVigentesEmp + Number(cuotaEstimada || 0);
  const salarioEmp = empSeleccionado ? Number(empSeleccionado.salario) : 0;
  const pctSalario = salarioEmp > 0 ? Math.min(100, (compromisoTotal / salarioEmp) * 100) : 0;

  return (
    <div>

      <div className="card">
        <div className="card-header">
          <h3 className="card-title">Parametrización de Tipos de Préstamo (RF-08)</h3>
        </div>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Línea de Crédito</th>
                <th>Monto Máximo</th>
                <th>Plazo Máximo</th>
                <th>Tasa Mensual</th>
                <th>Acción</th>
              </tr>
            </thead>
            <tbody>
              {tipos.map((t) => (
                <tr key={t.idTipo}>
                  <td><strong>{t.nombre}</strong></td>
                  <td>{formatCOP(t.montoMax)}</td>
                  <td>{t.plazoMax} meses</td>
                  <td><span className="badge badge-sky">{t.tasa}%</span></td>
                  <td>
                    <button className="btn btn-secondary btn-sm" onClick={() => setEditTipo({ ...t })}>
                      Configurar
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      <div className="card">
        <div className="card-header">
          <h3 className="card-title">Solicitar Préstamo y Validar Capacidad de Endeudamiento (RF-09, RF-10)</h3>
        </div>
        <form onSubmit={handleSolicitar}>
          <div className="form-grid">
            <div className="field">
              <label>Empleado Solicitante</label>
              <select required value={idEmpleado} onChange={(e) => setIdEmpleado(e.target.value)}>
                <option value="">Seleccione...</option>
                {empleados.filter((e) => e.activo).map((e) => (
                  <option key={e.idEmpleado} value={e.idEmpleado}>
                    {e.nombres} {e.apellidos} — Salario {formatCOP(e.salario)}
                  </option>
                ))}
              </select>
            </div>
            <div className="field">
              <label>Tipo de Préstamo</label>
              <select required value={idTipo} onChange={(e) => setIdTipo(e.target.value)}>
                <option value="">Seleccione...</option>
                {tipos.map((t) => (
                  <option key={t.idTipo} value={t.idTipo}>
                    {t.nombre} ({t.tasa}% · Máx {t.plazoMax}m)
                  </option>
                ))}
              </select>
            </div>
            <div className="field">
              <label>Monto Solicitado</label>
              <input type="number" required value={monto} onChange={(e) => setMonto(e.target.value)} />
            </div>
            <div className="field">
              <label>Plazo (meses)</label>
              <input type="number" required value={plazoMeses} onChange={(e) => setPlazoMeses(e.target.value)} />
            </div>
            <div className="field" style={{ justifyContent: 'flex-end' }}>
              <label style={{ display: 'flex', alignItems: 'center', gap: '8px', cursor: 'pointer' }}>
                <input type="checkbox" checked={descuentaNomina} onChange={(e) => setDescuentaNomina(e.target.checked)} />
                Descuento por nómina (Libranza)
              </label>
            </div>
          </div>

          {(cuotaEstimada !== null || empSeleccionado) && (
            <div style={{ marginTop: '14px', padding: '14px', borderRadius: '12px', background: '#f8fafc', border: '1px solid #e2e8f0' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', flexWrap: 'wrap', gap: '12px' }}>
                <div>
                  <span style={{ fontSize: '12px', color: '#64748b' }}>Cuota Mensual Estimada (Sistema Francés):</span>
                  <div style={{ fontSize: '20px', fontWeight: 800, color: '#0f172a' }}>
                    {cuotaEstimada ? formatCOP(cuotaEstimada) : '—'}
                  </div>
                </div>
                {empSeleccionado && (
                  <div style={{ minWidth: '280px', flex: 1 }}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '12.5px', fontWeight: 700 }}>
                      <span>Endeudamiento proyectado (Límite 50%)</span>
                      <span style={{ color: pctSalario > 50 ? '#e11d48' : '#059669' }}>
                        {pctSalario.toFixed(1)}% ({formatCOP(compromisoTotal)} / {formatCOP(salarioEmp * 0.5)})
                      </span>
                    </div>
                    <div className="progress-bar">
                      <div
                        className="progress-fill"
                        style={{
                          width: `${pctSalario}%`,
                          background: pctSalario > 50 ? '#e11d48' : '#059669',
                        }}
                      />
                    </div>
                  </div>
                )}
              </div>
            </div>
          )}

          <div style={{ marginTop: '14px' }}>
            <button className="btn btn-primary" disabled={busy} type="submit">
              {busy ? 'Procesando...' : '+ Solicitar Préstamo'}
            </button>
          </div>
        </form>
      </div>

      <div className="card">
        <div className="card-header">
          <h3 className="card-title">Préstamos, Firmas Digitales y Pagaré PDF (RF-11, RF-12, RF-17..RF-20, RF-24)</h3>
        </div>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>#</th>
                <th>Empleado</th>
                <th>Línea</th>
                <th>Monto / Plazo</th>
                <th>Cuota</th>
                <th>Libranza (RF-12)</th>
                <th>Estado</th>
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>
              {prestamos.map((p) => {
                const badgeClass =
                  p.estado === 'aprobado' || p.estado === 'en_pago'
                    ? 'badge-green'
                    : p.estado === 'solicitado'
                    ? 'badge-amber'
                    : 'badge-sky';
                const firmadoCompleto = p.estado === 'aprobado' || p.estado === 'en_pago' || p.estado === 'pagado';
                return (
                  <tr key={p.idPrestamo}>
                    <td><strong>#{p.idPrestamo}</strong></td>
                    <td>
                      <div>{p.empleadoNombre}</div>
                      <small style={{ color: '#64748b' }}>C.C. {p.empleadoDocumento}</small>
                    </td>
                    <td>{p.tipoNombre} ({p.tasa}%)</td>
                    <td>{formatCOP(p.monto)} · {p.plazoMeses}m</td>
                    <td><strong>{formatCOP(p.cuotaMensual)}</strong></td>
                    <td>
                      <button className="btn btn-secondary btn-sm" onClick={() => toggleLibranza(p)}>
                        {p.descuentaNomina ? 'Sí (Libranza)' : 'No'}
                      </button>
                    </td>
                    <td><span className={`badge ${badgeClass}`}>{p.estado.toUpperCase()}</span></td>
                    <td>
                      <div style={{ display: 'flex', gap: '6px', flexWrap: 'wrap' }}>
                        <button className="btn btn-secondary btn-sm" onClick={() => verPlan(p)}>
                          Amortización (RF-11)
                        </button>
                        {!firmadoCompleto && (
                          <button className="btn btn-whatsapp btn-sm" onClick={() => abrirFirmas(p)}>
                            Firmar OTP (RF-18..20)
                          </button>
                        )}
                        {firmadoCompleto && (
                          <button
                            className="btn btn-primary btn-sm"
                            onClick={() =>
                              femApi
                                .descargarPdfPrestamo(p.idPrestamo)
                                .then(() => onNotify('success', `Pagaré PDF del préstamo #${p.idPrestamo} descargado.`))
                                .catch((e) => onNotify('error', e.message))
                            }
                          >
                            Exportar PDF (RF-24)
                          </button>
                        )}
                      </div>
                    </td>
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </div>

      {planModal && (() => {
        const totalIntereses = planModal.plan.reduce((acc, pp) => acc + Number(pp.interes || 0), 0);
        const totalPagar = planModal.plan.reduce((acc, pp) => acc + Number(pp.cuota || 0), 0);
        return (
          <div className="modal-backdrop">
            <div className="modal-box" style={{ maxWidth: '860px' }}>
              <div className="card-header" style={{ alignItems: 'flex-start' }}>
                <div>
                  <div style={{ display: 'flex', alignItems: 'center', gap: '8px', flexWrap: 'wrap' }}>
                    <h3 className="card-title" style={{ margin: 0 }}>
                      Tabla de Amortización — Préstamo #{planModal.prestamo.idPrestamo}
                    </h3>
                    <span className="badge badge-sky">RF-11</span>
                    <span className="badge badge-green">Sistema Francés</span>
                  </div>
                  <small style={{ color: '#64748b' }}>
                    {planModal.prestamo.empleadoNombre} (C.C. {planModal.prestamo.empleadoDocumento}) · Línea{' '}
                    <strong>{planModal.prestamo.tipoNombre}</strong> ({planModal.prestamo.tasa}% mes · {planModal.prestamo.plazoMeses} cuotas)
                  </small>
                </div>
                <button className="btn btn-secondary btn-sm" onClick={() => setPlanModal(null)}>Cerrar</button>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(170px, 1fr))', gap: '12px', marginBottom: '18px' }}>
                <div style={{ padding: '14px', borderRadius: '14px', background: 'linear-gradient(135deg, #eff6ff, #e0f2fe)', border: '1px solid #bae6fd' }}>
                  <div style={{ fontSize: '11px', fontWeight: 800, color: '#0369a1', textTransform: 'uppercase' }}>Monto Prestado</div>
                  <div style={{ fontSize: '19px', fontWeight: 800, color: '#0f172a', marginTop: '4px' }}>
                    {formatCOP(planModal.prestamo.monto)}
                  </div>
                </div>
                <div style={{ padding: '14px', borderRadius: '14px', background: 'linear-gradient(135deg, #ecfdf5, #d1fae5)', border: '1px solid #a7f3d0' }}>
                  <div style={{ fontSize: '11px', fontWeight: 800, color: '#047857', textTransform: 'uppercase' }}>Cuota Mensual</div>
                  <div style={{ fontSize: '19px', fontWeight: 800, color: '#059669', marginTop: '4px' }}>
                    {formatCOP(planModal.prestamo.cuotaMensual)}
                  </div>
                </div>
                <div style={{ padding: '14px', borderRadius: '14px', background: 'linear-gradient(135deg, #fffbeb, #fef3c7)', border: '1px solid #fde68a' }}>
                  <div style={{ fontSize: '11px', fontWeight: 800, color: '#b45309', textTransform: 'uppercase' }}>Total Intereses</div>
                  <div style={{ fontSize: '19px', fontWeight: 800, color: '#d97706', marginTop: '4px' }}>
                    {formatCOP(totalIntereses)}
                  </div>
                </div>
                <div style={{ padding: '14px', borderRadius: '14px', background: 'linear-gradient(135deg, #f5f3ff, #ede9fe)', border: '1px solid #ddd6fe' }}>
                  <div style={{ fontSize: '11px', fontWeight: 800, color: '#6d28d9', textTransform: 'uppercase' }}>Total a Pagar</div>
                  <div style={{ fontSize: '19px', fontWeight: 800, color: '#7c3aed', marginTop: '4px' }}>
                    {formatCOP(totalPagar)}
                  </div>
                </div>
              </div>

              <div className="table-wrap" style={{ borderRadius: '14px', border: '1px solid #e2e8f0', overflow: 'hidden' }}>
                <table>
                  <thead>
                    <tr>
                      <th>Cuota</th>
                      <th>Vencimiento</th>
                      <th>Valor Cuota</th>
                      <th>Interés</th>
                      <th>Abono Capital</th>
                      <th>Saldo Restante</th>
                    </tr>
                  </thead>
                  <tbody>
                    {planModal.plan.map((pp, idx) => (
                      <tr key={pp.idPlan} style={{ background: idx % 2 === 1 ? '#f8fafc' : '#ffffff' }}>
                        <td>
                          <span className="badge badge-sky">#{pp.numeroCuota}</span>
                        </td>
                        <td style={{ color: '#475569', fontWeight: 600 }}>{pp.fechaVencimiento}</td>
                        <td><strong style={{ color: '#0f172a' }}>{formatCOP(pp.cuota)}</strong></td>
                        <td style={{ color: '#b45309', fontWeight: 600 }}>{formatCOP(pp.interes)}</td>
                        <td style={{ color: '#059669', fontWeight: 700 }}>{formatCOP(pp.abonoCapital)}</td>
                        <td>
                          {Number(pp.saldoRestante) === 0 ? (
                            <span className="badge badge-green">$ 0 (Saldado)</span>
                          ) : (
                            <strong style={{ color: '#334155' }}>{formatCOP(pp.saldoRestante)}</strong>
                          )}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        );
      })()}

      {firmasModal && (
        <div className="modal-backdrop">
          <div className="modal-box">
            <div className="card-header">
              <h3 className="card-title">
                Documento del Préstamo #{firmasModal.prestamo.idPrestamo} — Doble Firma OTP (RF-17..RF-20)
              </h3>
              <button className="btn btn-secondary btn-sm" onClick={() => setFirmasModal(null)}>Cerrar</button>
            </div>

            <div style={{ background: '#f8fafc', padding: '14px', borderRadius: '12px', border: '1px solid #e2e8f0', marginBottom: '16px', fontSize: '13.5px' }}>
              <div><strong>Pagaré / Contrato FEM:</strong> {firmasModal.prestamo.empleadoNombre} (C.C. {firmasModal.prestamo.empleadoDocumento})</div>
              <div>
                Monto: <strong>{formatCOP(firmasModal.prestamo.monto)}</strong> · Plazo: <strong>{firmasModal.prestamo.plazoMeses} meses</strong> · Cuota: <strong>{formatCOP(firmasModal.prestamo.cuotaMensual)}</strong>
              </div>
            </div>

            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px', marginBottom: '16px' }}>
              {['empleado', 'gerente'].map((rol) => {
                const firmaRol = [...firmasModal.firmas].reverse().find((f) => f.firmante === rol);
                const yaFirmo = firmaRol?.estado === 'firmado';
                return (
                  <div key={rol} style={{ padding: '14px', borderRadius: '12px', border: '1px solid #cbd5e1', background: yaFirmo ? '#ecfdf5' : '#fff' }}>
                    <div style={{ fontWeight: 800, textTransform: 'uppercase', fontSize: '12px', color: '#475569' }}>
                      Firma {rol}
                    </div>
                    <div style={{ margin: '6px 0' }}>
                      <span className={`badge ${yaFirmo ? 'badge-green' : 'badge-amber'}`}>
                        {yaFirmo ? `Firmado (${firmaRol.codigoOtp})` : firmaRol ? firmaRol.estado : 'Pendiente de envío'}
                      </span>
                    </div>
                    {!yaFirmo && (
                      <button
                        className="btn btn-whatsapp btn-sm"
                        disabled={busy}
                        onClick={() => enviarOtp(rol)}
                      >
                        Enviar OTP WhatsApp ({rol})
                      </button>
                    )}
                  </div>
                );
              })}
            </div>

            {otpSimulado?.codigoSimulado ? (
              <div className="wa-box">
                <div><strong>Simulador WhatsApp FEM ({otpSimulado.firmante}):</strong> Enviado a {otpSimulado.destinatario} ({otpSimulado.celular})</div>
                <div className="wa-otp">{otpSimulado.codigoSimulado}</div>
                <div style={{ fontSize: '12px', marginTop: '4px' }}>Vigencia: 10 minutos · Máximo 3 intentos</div>
              </div>
            ) : otpSimulado && otpSimulado.modoEnvio !== 'SIMULADO' ? (
              <div className="wa-box">
                <div>
                  <strong>WhatsApp Real ({otpSimulado.modoEnvio}):</strong> Código OTP enviado a{' '}
                  <strong>{otpSimulado.destinatario}</strong> ({otpSimulado.celular}).
                </div>
                <div style={{ fontSize: '12px', marginTop: '4px' }}>Revisa el WhatsApp del firmante · Vigencia: 10 minutos</div>
              </div>
            ) : null}

            <form onSubmit={confirmarFirma} style={{ display: 'flex', gap: '10px', alignItems: 'flex-end', flexWrap: 'wrap' }}>
              <div className="field" style={{ flex: 1 }}>
                <label>Ingresar Código OTP para firmar como: <strong>{firmanteActivo.toUpperCase()}</strong></label>
                <input
                  required
                  maxLength={6}
                  value={otpInput}
                  onChange={(e) => setOtpInput(e.target.value)}
                  placeholder="Código de 6 dígitos"
                />
              </div>
              <button className="btn btn-primary" disabled={busy} type="submit">
                Confirmar Firma ({firmanteActivo})
              </button>
            </form>
          </div>
        </div>
      )}

      {editTipo && (
        <div className="modal-backdrop">
          <div className="modal-box" style={{ maxWidth: '420px' }}>
            <div className="card-header">
              <h3 className="card-title">Configurar Línea: {editTipo.nombre}</h3>
              <button className="btn btn-secondary btn-sm" onClick={() => setEditTipo(null)}>Cerrar</button>
            </div>
            <form onSubmit={guardarParamTipo}>
              <div className="field" style={{ marginBottom: '10px' }}>
                <label>Monto Máximo</label>
                <input type="number" required value={editTipo.montoMax} onChange={(e) => setEditTipo({ ...editTipo, montoMax: e.target.value })} />
              </div>
              <div className="field" style={{ marginBottom: '10px' }}>
                <label>Plazo Máximo (meses)</label>
                <input type="number" required value={editTipo.plazoMax} onChange={(e) => setEditTipo({ ...editTipo, plazoMax: e.target.value })} />
              </div>
              <div className="field" style={{ marginBottom: '14px' }}>
                <label>Tasa Mensual (%)</label>
                <input type="number" step="0.01" required value={editTipo.tasa} onChange={(e) => setEditTipo({ ...editTipo, tasa: e.target.value })} />
              </div>
              <button className="btn btn-primary" style={{ width: '100%' }} type="submit">Guardar Parámetros</button>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
