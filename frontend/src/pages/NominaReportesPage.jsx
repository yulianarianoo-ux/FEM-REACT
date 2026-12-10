import React, { useState, useEffect } from 'react';
import { femApi, formatCOP } from '../api/femApi';
import { confirmarAccion } from '../utils/alerts';

export default function NominaReportesPage({ onNotify }) {

  const [periodo, setPeriodo] = useState(new Date().toISOString().slice(0, 7));

  const [nomina, setNomina] = useState(null);

  const [repPrestamos, setRepPrestamos] = useState([]);
  const [repEndeudamiento, setRepEndeudamiento] = useState([]);

  const [busy, setBusy] = useState(false);

  const cargarReportes = async (per = periodo) => {
    try {
      const [nom, rp, re] = await Promise.all([
        femApi.consultarNomina(per),
        femApi.reportePrestamos(),
        femApi.reporteEndeudamiento(),
      ]);
      setNomina(nom);
      setRepPrestamos(rp);
      setRepEndeudamiento(re);
    } catch (err) {
      onNotify('error', err.message);
    }
  };

  useEffect(() => {
    cargarReportes();
  }, []);

  const generarNomina = async (e) => {
    e.preventDefault();
    const ok = await confirmarAccion({
      title: `¿Generar nómina del período ${periodo}?`,
      text: 'Se liquidarán los aportes mensuales y las cuotas de préstamos aprobados (RN-09). Este historial no se elimina.',
      confirmText: 'Sí, generar descuentos',
      cancelText: 'Cancelar',
      icon: 'question',
    });
    if (!ok) return;

    setBusy(true);
    try {
      const res = await femApi.generarNomina(periodo);
      setNomina(res);
      onNotify('success', `Descuentos por nómina generados para el período ${periodo}.`);
      await cargarReportes(periodo);
    } catch (err) {
      onNotify('error', err.message);
    } finally {
      setBusy(false);
    }
  };

  return (
    <div>

      <div className="card">
        <div className="card-header">
          <h3 className="card-title">Generación y Reporte de Descuentos por Nómina (RF-21, RF-22, RN-09)</h3>
        </div>
        <form onSubmit={generarNomina} style={{ display: 'flex', gap: '12px', alignItems: 'flex-end', flexWrap: 'wrap', marginBottom: '18px' }}>
          <div className="field">
            <label>Período (YYYY-MM)</label>
            <input required value={periodo} onChange={(e) => setPeriodo(e.target.value)} placeholder="2026-12" />
          </div>
          <button className="btn btn-primary" disabled={busy} type="submit">
            {busy ? 'Generando...' : 'Generar Descuentos (RF-21)'}
          </button>
          <button className="btn btn-secondary" type="button" onClick={() => cargarReportes(periodo)}>
            Consultar Período
          </button>
        </form>

        {nomina && (
          <div>
            <div className="kpi-grid" style={{ marginBottom: '16px' }}>
              <div className="kpi-card">
                <div>
                  <div className="kpi-label">Período Consultado</div>
                  <div className="kpi-value">{nomina.periodo}</div>
                </div>
              </div>
              <div className="kpi-card">
                <div>
                  <div className="kpi-label">Total Recaudado</div>
                  <div className="kpi-value" style={{ color: '#059669' }}>{formatCOP(nomina.totalRecaudado)}</div>
                </div>
              </div>
              <div className="kpi-card">
                <div>
                  <div className="kpi-label">Registros de Descuento</div>
                  <div className="kpi-value">{nomina.detalle?.length || 0}</div>
                </div>
              </div>
            </div>

            <h4 style={{ marginBottom: '8px' }}>Consolidado por Empleado (RF-22)</h4>
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Documento</th>
                    <th>Empleado</th>
                    <th>Aporte al Fondo</th>
                    <th>Cuotas de Préstamos</th>
                    <th>Total Descuento</th>
                  </tr>
                </thead>
                <tbody>
                  {nomina.consolidadoPorEmpleado?.length ? (
                    nomina.consolidadoPorEmpleado.map((row) => (
                      <tr key={row.id_empleado}>
                        <td>{row.documento}</td>
                        <td><strong>{row.empleado}</strong></td>
                        <td>{formatCOP(row.total_aporte)}</td>
                        <td>{formatCOP(row.total_cuotas)}</td>
                        <td><strong style={{ color: '#059669' }}>{formatCOP(row.total_descuento)}</strong></td>
                      </tr>
                    ))
                  ) : (
                    <tr><td colSpan={5} style={{ textAlign: 'center', color: '#64748b' }}>No hay descuentos generados para el período {nomina.periodo}.</td></tr>
                  )}
                </tbody>
              </table>
            </div>
          </div>
        )}
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(380px, 1fr))', gap: '20px' }}>
        <div className="card">
          <div className="card-header">
            <div>
              <h3 className="card-title">Reporte de Préstamos por Tipo y Estado (RF-23)</h3>
              <small style={{ color: '#64748b' }}>
                Distribución visual por estado (solicitado, aprobado, en pago, pagado) y línea de crédito
              </small>
            </div>
            <span className="badge badge-violet">Deseable · Gráfica</span>
          </div>

          {(() => {
            const estadosConfig = [
              { key: 'solicitado', label: 'Solicitado', color: 'linear-gradient(90deg, #f59e0b, #fbbf24)', badge: 'badge-amber' },
              { key: 'aprobado', label: 'Aprobado', color: 'linear-gradient(90deg, #10b981, #34d399)', badge: 'badge-green' },
              { key: 'en_pago', label: 'En Pago', color: 'linear-gradient(90deg, #0284c7, #38bdf8)', badge: 'badge-sky' },
              { key: 'pagado', label: 'Pagado', color: 'linear-gradient(90deg, #7c3aed, #a78bfa)', badge: 'badge-violet' },
            ];
            const resumenEstados = estadosConfig.map((est) => {
              const filas = repPrestamos.filter((r) => String(r.estado || '').toLowerCase() === est.key);
              const cantidad = filas.reduce((acc, r) => acc + Number(r.cantidad || 0), 0);
              const monto = filas.reduce((acc, r) => acc + Number(r.monto_total || 0), 0);
              return { ...est, cantidad, monto };
            });
            const maxCant = Math.max(1, ...resumenEstados.map((e) => e.cantidad));

            const tiposMap = {};
            repPrestamos.forEach((r) => {
              const t = r.tipo_prestamo || 'Otro';
              if (!tiposMap[t]) tiposMap[t] = { tipo: t, cantidad: 0, monto: 0 };
              tiposMap[t].cantidad += Number(r.cantidad || 0);
              tiposMap[t].monto += Number(r.monto_total || 0);
            });
            const resumenTipos = Object.values(tiposMap);
            const maxMontoTipo = Math.max(1, ...resumenTipos.map((t) => t.monto));

            const formatMillones = (val) => {
              const num = Number(val || 0);
              if (num >= 1000000) return `$${(num / 1000000).toFixed(1)}M`;
              if (num >= 1000) return `$${Math.round(num / 1000)}K`;
              return `$${num}`;
            };

            return (
              <div style={{ display: 'flex', flexDirection: 'column', gap: '18px', marginBottom: '20px' }}>
                <div
                  style={{
                    padding: '18px',
                    borderRadius: '16px',
                    background: 'linear-gradient(180deg, #ffffff 0%, #f8fafc 100%)',
                    border: '1px solid #e2e8f0',
                    boxShadow: 'inset 0 1px 0 #ffffff, 0 4px 14px rgba(15, 23, 42, 0.04)',
                  }}
                >
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px', flexWrap: 'wrap', gap: '8px' }}>
                    <span style={{ fontSize: '12px', fontWeight: 800, color: '#0f172a', textTransform: 'uppercase', letterSpacing: '0.05em' }}>
                      Gráfico de Barras por Estado
                    </span>
                    <div style={{ display: 'flex', gap: '10px', flexWrap: 'wrap', fontSize: '11px', fontWeight: 700, color: '#475569' }}>
                      {resumenEstados.map((est) => (
                        <span key={est.key} style={{ display: 'inline-flex', alignItems: 'center', gap: '5px' }}>
                          <span style={{ width: '9px', height: '9px', borderRadius: '50%', background: est.color }} />
                          {est.label}
                        </span>
                      ))}
                    </div>
                  </div>

                  <div style={{ position: 'relative', height: '190px', display: 'flex', alignItems: 'flex-end', justifyContent: 'space-around', gap: '14px', padding: '26px 12px 0', borderBottom: '2px solid #cbd5e1' }}>
                    {[25, 50, 75, 100].map((pct) => (
                      <div
                        key={pct}
                        style={{
                          position: 'absolute',
                          left: 0,
                          right: 0,
                          bottom: `${pct * 0.85}%`,
                          borderTop: '1px dashed #e2e8f0',
                          pointerEvents: 'none',
                        }}
                      />
                    ))}
                    {resumenEstados.map((est) => {
                      const alturaPct = est.cantidad > 0 ? Math.max(14, (est.cantidad / maxCant) * 100) : 4;
                      return (
                        <div
                          key={est.key}
                          style={{
                            flex: 1,
                            maxWidth: '92px',
                            height: '100%',
                            display: 'flex',
                            flexDirection: 'column',
                            justifyContent: 'flex-end',
                            alignItems: 'center',
                            position: 'relative',
                            zIndex: 1,
                          }}
                        >
                          <div
                            style={{
                              fontSize: '11.5px',
                              fontWeight: 800,
                              color: '#0f172a',
                              background: '#ffffff',
                              border: '1px solid #e2e8f0',
                              padding: '2px 8px',
                              borderRadius: '999px',
                              marginBottom: '6px',
                              boxShadow: '0 2px 6px rgba(15, 23, 42, 0.08)',
                            }}
                          >
                            {est.cantidad}
                          </div>
                          <div
                            title={`${est.label}: ${est.cantidad} créditos (${formatCOP(est.monto)})`}
                            style={{
                              width: '44px',
                              height: `${alturaPct}%`,
                              background: est.color,
                              borderRadius: '12px 12px 3px 3px',
                              boxShadow: est.cantidad > 0 ? '0 8px 18px rgba(15, 23, 42, 0.16)' : 'none',
                              opacity: est.cantidad > 0 ? 1 : 0.35,
                              transition: 'height 0.45s cubic-bezier(0.22, 1, 0.36, 1)',
                            }}
                          />
                        </div>
                      );
                    })}
                  </div>

                  <div style={{ display: 'flex', justifyContent: 'space-around', gap: '14px', padding: '10px 12px 0' }}>
                    {resumenEstados.map((est) => (
                      <div key={est.key} style={{ flex: 1, maxWidth: '92px', textAlign: 'center' }}>
                        <div style={{ fontSize: '12px', fontWeight: 800, color: '#1e293b' }}>{est.label}</div>
                        <div style={{ fontSize: '11px', fontWeight: 600, color: '#64748b' }}>{formatMillones(est.monto)}</div>
                      </div>
                    ))}
                  </div>
                </div>

                <div
                  style={{
                    padding: '18px',
                    borderRadius: '16px',
                    background: 'linear-gradient(180deg, #ffffff 0%, #f8fafc 100%)',
                    border: '1px solid #e2e8f0',
                    boxShadow: 'inset 0 1px 0 #ffffff, 0 4px 14px rgba(15, 23, 42, 0.04)',
                  }}
                >
                  <div style={{ fontSize: '12px', fontWeight: 800, color: '#0f172a', marginBottom: '16px', textTransform: 'uppercase', letterSpacing: '0.05em' }}>
                    Gráfico de Barras por Tipo de Préstamo (Monto)
                  </div>

                  <div style={{ position: 'relative', height: '190px', display: 'flex', alignItems: 'flex-end', justifyContent: 'space-around', gap: '14px', padding: '26px 12px 0', borderBottom: '2px solid #cbd5e1' }}>
                    {[25, 50, 75, 100].map((pct) => (
                      <div
                        key={pct}
                        style={{
                          position: 'absolute',
                          left: 0,
                          right: 0,
                          bottom: `${pct * 0.85}%`,
                          borderTop: '1px dashed #e2e8f0',
                          pointerEvents: 'none',
                        }}
                      />
                    ))}
                    {resumenTipos.map((t, idx) => {
                      const colores = [
                        'linear-gradient(180deg, #38bdf8, #0284c7)',
                        'linear-gradient(180deg, #34d399, #059669)',
                        'linear-gradient(180deg, #a78bfa, #7c3aed)',
                        'linear-gradient(180deg, #fbbf24, #ea580c)',
                      ];
                      const alturaPct = t.monto > 0 ? Math.max(14, (t.monto / maxMontoTipo) * 100) : 4;
                      return (
                        <div
                          key={t.tipo}
                          style={{
                            flex: 1,
                            maxWidth: '100px',
                            height: '100%',
                            display: 'flex',
                            flexDirection: 'column',
                            justifyContent: 'flex-end',
                            alignItems: 'center',
                            position: 'relative',
                            zIndex: 1,
                          }}
                        >
                          <div
                            style={{
                              fontSize: '11px',
                              fontWeight: 800,
                              color: '#0f172a',
                              background: '#ffffff',
                              border: '1px solid #e2e8f0',
                              padding: '2px 8px',
                              borderRadius: '999px',
                              marginBottom: '6px',
                              boxShadow: '0 2px 6px rgba(15, 23, 42, 0.08)',
                            }}
                          >
                            {formatMillones(t.monto)}
                          </div>
                          <div
                            title={`${t.tipo}: ${t.cantidad} créditos (${formatCOP(t.monto)})`}
                            style={{
                              width: '44px',
                              height: `${alturaPct}%`,
                              background: colores[idx % colores.length],
                              borderRadius: '12px 12px 3px 3px',
                              boxShadow: t.monto > 0 ? '0 8px 18px rgba(15, 23, 42, 0.16)' : 'none',
                              opacity: t.monto > 0 ? 1 : 0.35,
                              transition: 'height 0.45s cubic-bezier(0.22, 1, 0.36, 1)',
                            }}
                          />
                        </div>
                      );
                    })}
                  </div>

                  <div style={{ display: 'flex', justifyContent: 'space-around', gap: '14px', padding: '10px 12px 0' }}>
                    {resumenTipos.map((t) => (
                      <div key={t.tipo} style={{ flex: 1, maxWidth: '100px', textAlign: 'center' }}>
                        <div style={{ fontSize: '12px', fontWeight: 800, color: '#1e293b' }}>{t.tipo}</div>
                        <div style={{ fontSize: '11px', fontWeight: 600, color: '#64748b' }}>{t.cantidad} créditos</div>
                      </div>
                    ))}
                  </div>
                </div>
              </div>
            );
          })()}

          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Tipo</th>
                  <th>Estado</th>
                  <th>Cantidad</th>
                  <th>Monto Total</th>
                </tr>
              </thead>
              <tbody>
                {repPrestamos.map((r, i) => {
                  const est = String(r.estado || '').toLowerCase();
                  const badgeClass =
                    est === 'aprobado'
                      ? 'badge-green'
                      : est === 'en_pago'
                      ? 'badge-sky'
                      : est === 'pagado'
                      ? 'badge-violet'
                      : est === 'solicitado'
                      ? 'badge-amber'
                      : 'badge-sky';
                  return (
                    <tr key={i}>
                      <td><strong>{r.tipo_prestamo}</strong></td>
                      <td>
                        <span className={`badge ${badgeClass}`}>
                          {r.estado ? r.estado.replace('_', ' ').toUpperCase() : 'SIN CRÉDITOS'}
                        </span>
                      </td>
                      <td>{r.cantidad}</td>
                      <td><strong>{formatCOP(r.monto_total)}</strong></td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        </div>

        <div className="card">
          <div className="card-header">
            <h3 className="card-title">Capacidad de Endeudamiento por Empleado (Sec. 6.2)</h3>
          </div>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Empleado</th>
                  <th>Salario</th>
                  <th>Aporte + Cuotas</th>
                  <th>% Salario</th>
                </tr>
              </thead>
              <tbody>
                {repEndeudamiento.map((r) => (
                  <tr key={r.id_empleado}>
                    <td><strong>{r.empleado}</strong></td>
                    <td>{formatCOP(r.salario)}</td>
                    <td>{formatCOP(Number(r.aporte_mensual) + Number(r.total_cuotas))}</td>
                    <td>
                      <span className={`badge ${Number(r.porcentaje_salario) > 50 ? 'badge-rose' : 'badge-green'}`}>
                        {r.porcentaje_salario}%
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      </div>
    </div>
  );
}
