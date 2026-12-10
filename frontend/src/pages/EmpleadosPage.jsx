/**
 * PARA QUÉ SIRVE ESTE COMPONENTE (EmpleadosPage.jsx):
 * Es la pantalla del Módulo 3.1 (Empleados y Cargos: RF-01 a RF-04) y 3.4 (Actualización con OTP: RF-13 a RF-16).
 *
 * QUÉ HACE:
 * 1. RF-01 y RF-02: Muestra el modal para registrar un nuevo empleado con sus 7 datos personales, cargo y salario.
 * 2. RF-03: Lista todos los empleados y permite buscarlos en tiempo real por documento, apellido o nombre.
 * 3. RF-04: Permite inactivar o reactivar empleados (borrado lógico) y filtrarlos con "Mostrar inactivos".
 * 4. RF-13..RF-16: Gestiona la edición de datos mediante código OTP enviado por WhatsApp.
 */

import React, { useState } from 'react';

import { femApi, formatCOP } from '../api/femApi';

import { confirmarAccion } from '../utils/alerts';

// RF-01 y RF-02: Estado inicial del formulario con los 7 datos personales, cargoId y salario
const EMPTY_FORM = {
  documento: '', // RF-01: Cédula única del empleado
  nombres: '', // RF-01: Nombres
  apellidos: '', // RF-01: Apellidos
  celular: '', // RF-01: Celular WhatsApp único
  correo: '', // RF-01: Correo electrónico
  direccion: '', // RF-01: Dirección de residencia
  fechaNacimiento: '1995-01-15', // RF-01: Fecha de nacimiento (YYYY-MM-DD)
  cargoId: '', // RF-02: ID del cargo seleccionado
  salario: '', // RF-02: Salario mensual asignado
};

// 4. COMPONENTE DE INTERFAZ (Módulo 3.1 Empleados y Cargos: RF-01..RF-04)
export default function EmpleadosPage({ cargos, empleados, actualizaciones, onRefresh, onNotify }) {

  // Texto escrito en el buscador (RF-03)
  const [filtro, setFiltro] = useState('');

  // Checkbox para incluir o ocultar empleados inactivos (RF-04)
  const [incluirInactivos, setIncluirInactivos] = useState(false);

  // Controla si el modal de crear nuevo empleado está abierto (RF-01)
  const [showCreateModal, setShowCreateModal] = useState(false);

  // Almacena los datos que el usuario digita en el formulario de creación (RF-01, RF-02)
  const [form, setForm] = useState(EMPTY_FORM);

  // Almacena los datos del empleado seleccionado para editar con OTP (RF-03, RF-13)
  const [editTarget, setEditTarget] = useState(null);

  // Controla el modal para ingresar el código OTP de WhatsApp (RF-15)
  const [otpModal, setOtpModal] = useState(null);

  // Código OTP digitado por el usuario
  const [codigoOtp, setCodigoOtp] = useState('');

  // Evita doble envío mientras una petición está en curso
  const [busy, setBusy] = useState(false);

  // RF-03: Filtra la lista de empleados en tiempo real por documento, apellido o nombre (y estado activo/inactivo)
  const filtrados = empleados.filter((e) => {
    // RF-04: Si no está marcado "Mostrar inactivos", oculta empleados con activo = false
    if (!incluirInactivos && !e.activo) return false;
    // Si el buscador está vacío, muestra todos
    if (!filtro.trim()) return true;
    // Convierte a minúsculas para comparar sin distinguir mayúsculas
    const q = filtro.toLowerCase();
    return (
      e.documento.toLowerCase().includes(q) ||
      e.apellidos.toLowerCase().includes(q) ||
      e.nombres.toLowerCase().includes(q)
    );
  });

  // RF-02: Al elegir un cargo, autocompleta el salario base definido en el catálogo de cargos
  const handleCargoChange = (cargoId, isEdit = false) => {
    // Busca el objeto cargo correspondiente al ID seleccionado
    const cargo = cargos.find((c) => String(c.idCargo) === String(cargoId));

    if (isEdit) {
      // Si es edición, actualiza cargoIdNuevo y salarioNuevo
      setEditTarget((prev) => ({
        ...prev,
        cargoIdNuevo: cargoId,
        salarioNuevo: cargo ? cargo.salario : prev.salarioNuevo,
      }));
    } else {
      // Si es creación, actualiza cargoId y salario en el formulario
      setForm((prev) => ({
        ...prev,
        cargoId,
        salario: cargo ? cargo.salario : prev.salario,
      }));
    }
  };

  const cerrarModalCrear = async () => {
    const ok = await confirmarAccion({
      title: '¿Cancelar registro?',
      text: 'Se perderán los datos ingresados en el formulario.',
      confirmText: 'Sí, cancelar',
      cancelText: 'Seguir editando',
      icon: 'warning',
      danger: true,
    });

    if (ok) {
      setShowCreateModal(false);
      setForm(EMPTY_FORM);
    }
  };

  // RF-01 y RF-02: Envía el nuevo empleado al backend (POST /api/empleados) y refresca la tabla
  const handleCrear = async (e) => {
    // Evita que el formulario recargue la página HTML
    e.preventDefault();
    setBusy(true);
    try {
      // Envía los datos al backend convirtiendo cargoId y salario a número
      await femApi.crearEmpleado({
        ...form,
        cargoId: Number(form.cargoId),
        salario: Number(form.salario),
      });
      // Limpia el formulario, cierra el modal y muestra mensaje de éxito
      setForm(EMPTY_FORM);
      setShowCreateModal(false);
      onNotify('success', 'Empleado registrado correctamente.');
      // Recarga la lista de empleados desde el backend
      await onRefresh();
    } catch (err) {
      // Si el backend rechaza (ej. documento o celular duplicado), muestra el error
      onNotify('error', err.message);
    } finally {
      setBusy(false);
    }
  };

  // RF-04: Inactiva o reactiva un empleado (borrado lógico vía PATCH /api/empleados/{id}/estado)
  const handleEstado = async (emp, activo) => {
    // Pide confirmación visual antes de cambiar el estado del empleado
    const ok = await confirmarAccion({
      title: activo ? '¿Reactivar empleado?' : '¿Inactivar empleado?',
      text: activo
        ? `${emp.nombres} ${emp.apellidos} volverá a estar activo en el sistema.`
        : `${emp.nombres} ${emp.apellidos} quedará inactivo (borrado lógico) y no podrá solicitar préstamos.`,
      confirmText: activo ? 'Sí, reactivar' : 'Sí, inactivar',
      cancelText: 'Cancelar',
      icon: 'warning',
      danger: !activo,
    });
    if (!ok) return;

    try {
      // Llama al endpoint PATCH para cambiar activo = true/false en MySQL
      await femApi.cambiarEstadoEmpleado(emp.idEmpleado, activo);
      onNotify('success', activo ? 'Empleado reactivado.' : 'Empleado inactivado (borrado lógico).');
      // Refresca la tabla en pantalla
      await onRefresh();
    } catch (err) {
      onNotify('error', err.message);
    }
  };

  // RF-03 y RF-13: Abre el modal de edición cargando los datos actuales del empleado seleccionado
  const abrirEdicion = (emp) => {
    setEditTarget({
      idEmpleado: emp.idEmpleado, // ID del empleado a modificar
      documento: emp.documento, // Cédula (solo referencia)
      nombresNuevo: emp.nombres, // Nombres actuales editables
      apellidosNuevo: emp.apellidos, // Apellidos actuales editables
      celularNuevo: emp.celular, // Celular actual editable
      correoNuevo: emp.correo || '', // Correo actual (si es null usa '')
      direccionNueva: emp.direccion || '', // Dirección actual (si es null usa '')
      cargoIdNuevo: emp.cargoId, // Cargo actual
      salarioNuevo: emp.salario, // Salario actual
    });
  };

  // Cancela el modal de edición con confirmación previa
  const cancelarEdicion = async () => {
    const ok = await confirmarAccion({
      title: '¿Cancelar actualización?',
      text: 'No se enviará el código OTP ni se guardarán cambios.',
      confirmText: 'Sí, cerrar',
      cancelText: 'Continuar',
      icon: 'warning',
      danger: true,
    });
    // Si el usuario confirma, cierra el modal limpiando editTarget
    if (ok) setEditTarget(null);
  };

  // RF-13 y RF-14: Envía la solicitud de cambio al backend, deja el cambio pendiente y envía OTP por WhatsApp
  const solicitarCambioConFirma = async (e) => {
    e.preventDefault(); // Evita recarga de la página
    setBusy(true); // Deshabilita botón mientras responde el servidor
    try {
      // Llama POST /api/firmas/actualizaciones convirtiendo cargo y salario a número
      const resp = await femApi.solicitarActualizacion({
        ...editTarget,
        cargoIdNuevo: Number(editTarget.cargoIdNuevo),
        salarioNuevo: Number(editTarget.salarioNuevo),
      });

      // Cierra el modal de edición y limpia el campo de código OTP
      setEditTarget(null);
      setCodigoOtp('');

      // Abre el modal de firma OTP mostrando los datos del envío por WhatsApp
      setOtpModal({
        idActualizacion: resp.actualizacion.idActualizacion,
        destinatario: resp.destinatario,
        celular: resp.celular,
        codigoSimulado: resp.codigoSimulado,
        modoEnvio: resp.modoEnvio,
      });

      onNotify('success', 'Solicitud de actualización creada. Código OTP enviado por WhatsApp.');
      await onRefresh(); // Actualiza la tabla de historial pendiente
    } catch (err) {
      onNotify('error', err.message);
    } finally {
      setBusy(false);
    }
  };

  // RF-15 y RF-16: Valida el código OTP ingresado; si es correcto, aplica el cambio en MySQL
  const confirmarFirmaActualizacion = async (e) => {
    e.preventDefault(); // Evita recarga de la página
    setBusy(true);
    try {
      // Llama POST /api/firmas/actualizaciones/{id}/firmar enviando el código OTP
      const resp = await femApi.firmarActualizacion(otpModal.idActualizacion, codigoOtp);

      if (resp.reenviado) {
        // Si falló 3 veces, el backend genera un nuevo OTP y lo muestra actualizado
        setOtpModal((prev) => ({ ...prev, codigoSimulado: resp.codigoSimulado }));
        setCodigoOtp('');
        onNotify('error', resp.mensaje);
      } else {
        // Si el OTP es válido, cierra el modal y recarga la tabla con los datos ya actualizados
        setOtpModal(null);
        onNotify('success', resp.mensaje);
        await onRefresh();
      }
    } catch (err) {
      onNotify('error', err.message);
    } finally {
      setBusy(false);
    }
  };

  // Renderizado JSX: dibuja la tabla, el historial OTP y los 3 modales en pantalla
  return (
    <div>

      {/* Tarjeta principal del Directorio de Empleados (RF-01..RF-04) */}
      <div className="card">
        <div className="card-header">
          <div>
            <h3 className="card-title">Directorio de Empleados (RF-01..RF-04)</h3>
            <small style={{ color: '#64748b' }}>
              Consulta, registra, inactiva o actualiza datos con firma digital OTP
            </small>
          </div>

          {/* Controles superiores: buscador (RF-03), checkbox inactivos (RF-04) y botón crear (RF-01) */}
          <div style={{ display: 'flex', gap: '10px', alignItems: 'center', flexWrap: 'wrap' }}>
            {/* RF-03: Cada tecla escrita actualiza 'filtro' y recalcula 'filtrados' en tiempo real */}
            <input
              style={{ padding: '8px 12px', borderRadius: '10px', border: '1px solid #cbd5e1', minWidth: '230px' }}
              placeholder="Buscar por documento o apellido... (RF-03)"
              value={filtro}
              onChange={(e) => setFiltro(e.target.value)}
            />
            {/* RF-04: Checkbox que alterna incluirInactivos entre true y false */}
            <label style={{ fontSize: '13px', display: 'flex', alignItems: 'center', gap: '6px' }}>
              <input type="checkbox" checked={incluirInactivos} onChange={(e) => setIncluirInactivos(e.target.checked)} />
              Mostrar inactivos
            </label>
            {/* RF-01: Abre el Modal 1 para registrar un nuevo empleado */}
            <button className="btn btn-primary" onClick={() => setShowCreateModal(true)}>
              + Nuevo Empleado (RF-01)
            </button>
          </div>
        </div>

        {/* Tabla del directorio de empleados */}
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Documento</th>
                <th>Nombre Completo</th>
                <th>Celular WhatsApp</th>
                <th>Cargo</th>
                <th>Salario</th>
                <th>Estado</th>
                <th>Acciones</th>
              </tr>
            </thead>
            <tbody>

              {/* RF-03: Recorre el arreglo 'filtrados' y dibuja una fila <tr> por cada empleado */}
              {filtrados.map((emp) => (
                <tr key={emp.idEmpleado}>
                  <td><strong>{emp.documento}</strong></td>
                  <td>

                    {/* Avatar con iniciales + nombre completo + correo */}
                    <div className="avatar-cell">
                      <div className="avatar-circle">
                        {(emp.nombres?.[0] || '') + (emp.apellidos?.[0] || '')}
                      </div>
                      <div>
                        <div style={{ fontWeight: 700 }}>{emp.nombres} {emp.apellidos}</div>
                        <small style={{ color: '#64748b' }}>{emp.correo}</small>
                      </div>
                    </div>
                  </td>
                  <td>{emp.celular}</td>
                  <td>{emp.cargoNombre}</td>

                  {/* formatCOP da formato de moneda colombiana ($ X.XXX.XXX) */}
                  <td>{formatCOP(emp.salario)}</td>
                  <td>

                    {/* RF-04: Badge verde si está Activo, rojo si está Inactivo */}
                    <span className={`badge ${emp.activo ? 'badge-green' : 'badge-rose'}`}>
                      {emp.activo ? 'Activo' : 'Inactivo'}
                    </span>
                  </td>
                  <td>

                    {/* Botones de acción por fila: Editar con OTP (RF-03/RF-13) e Inactivar/Reactivar (RF-04) */}
                    <div style={{ display: 'flex', gap: '6px', flexWrap: 'wrap' }}>
                      <button className="btn btn-whatsapp btn-sm" onClick={() => abrirEdicion(emp)}>
                        Editar OTP (RF-03, RF-13)
                      </button>
                      {emp.activo ? (
                        <button className="btn btn-danger btn-sm" onClick={() => handleEstado(emp, false)}>
                          Inactivar (RF-04)
                        </button>
                      ) : (
                        <button className="btn btn-secondary btn-sm" onClick={() => handleEstado(emp, true)}>
                          Reactivar (RF-04)
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* RF-13..RF-16: Historial de actualizaciones con firma OTP (solo aparece si hay registros) */}
      {actualizaciones.length > 0 && (
        <div className="card">
          <div className="card-header">
            <h3 className="card-title">Historial de Actualizaciones con Firma OTP (RF-13..RF-16)</h3>
          </div>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Documento</th>
                  <th>Nuevos Datos</th>
                  <th>Nuevo Salario</th>
                  <th>Estado</th>
                  <th>Acción</th>
                </tr>
              </thead>
              <tbody>

                {actualizaciones.map((a) => (
                  <tr key={a.idActualizacion}>
                    <td>#{a.idActualizacion}</td>
                    <td>{a.empleadoDocumento}</td>
                    <td>{a.nombresNuevo} {a.apellidosNuevo} · {a.celularNuevo}</td>
                    <td>{formatCOP(a.salarioNuevo)}</td>
                    <td>
                      <span className={`badge ${a.estado === 'aplicado' ? 'badge-green' : 'badge-amber'}`}>
                        {a.estado === 'aplicado' ? 'Firmado y Aplicado' : 'Pendiente de Firma'}
                      </span>
                    </td>
                    <td>
                      {a.estado !== 'aplicado' && (
                        <button
                          className="btn btn-whatsapp btn-sm"
                          onClick={() => {
                            setCodigoOtp('');
                            setOtpModal({
                              idActualizacion: a.idActualizacion,
                              destinatario: `${a.nombresNuevo} ${a.apellidosNuevo}`,
                              celular: a.empleadoDocumento,
                            });
                          }}
                        >
                          Firmar OTP (RF-15)
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* MODAL 1 (RF-01 y RF-02): Se muestra únicamente cuando showCreateModal es true */}
      {showCreateModal && (
        <div className="modal-backdrop">
          <div className="modal-box">
            <div className="card-header">
              <h3 className="card-title">Registrar Nuevo Empleado (RF-01, RF-02)</h3>
              <button className="btn btn-secondary btn-sm" onClick={cerrarModalCrear}>Cancelar</button>
            </div>

            {/* Al enviar el formulario ejecuta handleCrear */}
            <form onSubmit={handleCrear}>
              <div className="form-grid">
                {/* RF-01: Campo Documento conectado al estado form.documento */}
                <div className="field">
                  <label>Documento (Único)</label>
                  <input required value={form.documento} onChange={(e) => setForm({ ...form, documento: e.target.value })} placeholder="Ej: 1049650200" />
                </div>
                {/* RF-01: Campo Nombres */}
                <div className="field">
                  <label>Nombres</label>
                  <input required value={form.nombres} onChange={(e) => setForm({ ...form, nombres: e.target.value })} />
                </div>
                {/* RF-01: Campo Apellidos */}
                <div className="field">
                  <label>Apellidos</label>
                  <input required value={form.apellidos} onChange={(e) => setForm({ ...form, apellidos: e.target.value })} />
                </div>
                {/* RF-01: Campo Celular WhatsApp */}
                <div className="field">
                  <label>Celular WhatsApp (Único)</label>
                  <input required value={form.celular} onChange={(e) => setForm({ ...form, celular: e.target.value })} placeholder="573001112233" />
                </div>
                {/* RF-01: Campo Correo */}
                <div className="field">
                  <label>Correo</label>
                  <input type="email" value={form.correo} onChange={(e) => setForm({ ...form, correo: e.target.value })} />
                </div>
                {/* RF-01: Campo Dirección */}
                <div className="field">
                  <label>Dirección</label>
                  <input value={form.direccion} onChange={(e) => setForm({ ...form, direccion: e.target.value })} />
                </div>
                {/* RF-01: Campo Fecha de Nacimiento */}
                <div className="field">
                  <label>Fecha de Nacimiento</label>
                  <input type="date" required value={form.fechaNacimiento} onChange={(e) => setForm({ ...form, fechaNacimiento: e.target.value })} />
                </div>
                {/* RF-02: Selector de Cargo; al cambiar llama handleCargoChange para autocompletar el salario */}
                <div className="field">
                  <label>Cargo</label>
                  <select required value={form.cargoId} onChange={(e) => handleCargoChange(e.target.value)}>
                    <option value="">Seleccione un cargo...</option>
                    {cargos.map((c) => (
                      <option key={c.idCargo} value={c.idCargo}>{c.nombre}</option>
                    ))}
                  </select>
                </div>
                {/* RF-02: Campo Salario Mensual */}
                <div className="field">
                  <label>Salario Mensual</label>
                  <input type="number" required value={form.salario} onChange={(e) => setForm({ ...form, salario: e.target.value })} />
                </div>
              </div>

              <div style={{ marginTop: '18px', display: 'flex', gap: '10px', justifyContent: 'flex-end' }}>
                <button className="btn btn-secondary" type="button" onClick={cerrarModalCrear}>
                  Cancelar
                </button>
                <button className="btn btn-primary" disabled={busy} type="submit">
                  {busy ? 'Guardando...' : '+ Guardar Empleado'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* MODAL 2 (RF-03 y RF-13): Se muestra cuando editTarget tiene un empleado seleccionado */}
      {editTarget && (
        <div className="modal-backdrop">
          <div className="modal-box">
            <div className="card-header">
              <h3 className="card-title">Actualizar Datos con Autorización WhatsApp (RF-13)</h3>
              <button className="btn btn-secondary btn-sm" onClick={cancelarEdicion}>Cancelar</button>
            </div>
            <p style={{ fontSize: '13.5px', color: '#64748b', marginTop: 0 }}>
              El cambio quedará en estado <strong>pendiente de firma</strong> hasta que el empleado ingrese el código OTP enviado a su WhatsApp.
            </p>

            {/* Al enviar el formulario ejecuta solicitarCambioConFirma (RF-13 y RF-14) */}
            <form onSubmit={solicitarCambioConFirma}>
              <div className="form-grid">
                {/* Campo Nombres nuevos conectado a editTarget.nombresNuevo */}
                <div className="field">
                  <label>Nombres</label>
                  <input required value={editTarget.nombresNuevo} onChange={(e) => setEditTarget({ ...editTarget, nombresNuevo: e.target.value })} />
                </div>
                {/* Campo Apellidos nuevos */}
                <div className="field">
                  <label>Apellidos</label>
                  <input required value={editTarget.apellidosNuevo} onChange={(e) => setEditTarget({ ...editTarget, apellidosNuevo: e.target.value })} />
                </div>
                {/* Campo Celular WhatsApp nuevo */}
                <div className="field">
                  <label>Celular WhatsApp</label>
                  <input required value={editTarget.celularNuevo} onChange={(e) => setEditTarget({ ...editTarget, celularNuevo: e.target.value })} />
                </div>
                {/* Campo Correo nuevo */}
                <div className="field">
                  <label>Correo</label>
                  <input value={editTarget.correoNuevo} onChange={(e) => setEditTarget({ ...editTarget, correoNuevo: e.target.value })} />
                </div>
                {/* Campo Dirección nueva */}
                <div className="field">
                  <label>Dirección</label>
                  <input value={editTarget.direccionNueva} onChange={(e) => setEditTarget({ ...editTarget, direccionNueva: e.target.value })} />
                </div>
                {/* Selector de Cargo nuevo; isEdit=true actualiza cargoIdNuevo y salarioNuevo */}
                <div className="field">
                  <label>Cargo</label>
                  <select value={editTarget.cargoIdNuevo} onChange={(e) => handleCargoChange(e.target.value, true)}>
                    {cargos.map((c) => (
                      <option key={c.idCargo} value={c.idCargo}>{c.nombre}</option>
                    ))}
                  </select>
                </div>
                {/* Campo Salario nuevo */}
                <div className="field">
                  <label>Salario</label>
                  <input type="number" required value={editTarget.salarioNuevo} onChange={(e) => setEditTarget({ ...editTarget, salarioNuevo: e.target.value })} />
                </div>
              </div>
              <div style={{ marginTop: '16px', display: 'flex', gap: '10px', justifyContent: 'flex-end' }}>
                <button className="btn btn-secondary" type="button" onClick={cancelarEdicion}>
                  Cancelar
                </button>
                <button className="btn btn-whatsapp" disabled={busy} type="submit">
                  Enviar OTP por WhatsApp y Dejar Pendiente
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* MODAL 3 (RF-15): Se muestra cuando otpModal está activo para ingresar el código OTP */}
      {otpModal && (
        <div className="modal-backdrop">
          <div className="modal-box" style={{ maxWidth: '480px' }}>
            <div className="card-header">
              <h3 className="card-title">Firmar Actualización con OTP (RF-15)</h3>
              <button className="btn btn-secondary btn-sm" onClick={() => setOtpModal(null)}>Cerrar</button>
            </div>
            <p style={{ fontSize: '13.5px' }}>
              Destinatario: <strong>{otpModal.destinatario}</strong> ({otpModal.celular})
            </p>

            {/* Si el envío fue en modo SIMULADO muestra el código; si fue real (Cloud API / Twilio / CallMeBot) confirma el envío */}
            {otpModal.codigoSimulado ? (
              <div className="wa-box">
                <div><strong>Simulador WhatsApp FEM:</strong> Su código de firma digital es:</div>
                <div className="wa-otp">{otpModal.codigoSimulado}</div>
                <div style={{ fontSize: '12px', marginTop: '6px' }}>Vigencia: 10 minutos · Máximo 3 intentos</div>
              </div>
            ) : otpModal.modoEnvio && otpModal.modoEnvio !== 'SIMULADO' ? (
              <div className="wa-box">
                <div><strong>WhatsApp Real ({otpModal.modoEnvio}):</strong> Código OTP enviado al celular <strong>{otpModal.celular}</strong>.</div>
                <div style={{ fontSize: '12px', marginTop: '6px' }}>Revisa tu WhatsApp · Vigencia: 10 minutos · Máximo 3 intentos</div>
              </div>
            ) : null}

            {/* Al enviar ejecuta confirmarFirmaActualizacion (RF-15 y RF-16) */}
            <form onSubmit={confirmarFirmaActualizacion}>
              <div className="field">
                <label>Ingrese el código de 6 dígitos</label>
                {/* Input de 6 dígitos conectado a codigoOtp */}
                <input
                  required
                  maxLength={6}
                  value={codigoOtp}
                  onChange={(e) => setCodigoOtp(e.target.value)}
                  placeholder="000000"
                  style={{ fontSize: '18px', letterSpacing: '3px', textAlign: 'center' }}
                />
              </div>
              <div style={{ marginTop: '14px' }}>
                <button className="btn btn-primary" style={{ width: '100%' }} disabled={busy} type="submit">
                  Validar OTP y Aplicar Cambio
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
