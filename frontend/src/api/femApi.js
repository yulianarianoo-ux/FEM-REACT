/**
 * PARA QUÉ SIRVE ESTE ARCHIVO (femApi.js):
 * Es el cliente HTTP (puente de comunicación) entre React y el backend Java Spring Boot.
 *
 * QUÉ HACE:
 * Centraliza todas las peticiones fetch() hacia '/api/...', convierte las respuestas JSON en objetos
 * JavaScript y captura cualquier error del servidor (400, 403, 404, 500) para mostrarlo en la interfaz.
 */

// Prefijo base: Vite redirige /api hacia http://localhost:8080/api (backend Java)
const BASE = '/api';

// Función genérica que ejecuta todas las peticiones HTTP (GET, POST, PUT, PATCH)
async function request(path, options = {}) {

  // Envía la petición al backend con cabecera JSON por defecto
  const res = await fetch(`${BASE}${path}`, {
    headers: { 'Content-Type': 'application/json', ...(options.headers || {}) },
    ...options,
  });

  // Si el servidor responde con error (400, 403, 404, 500), extrae el mensaje de error
  if (!res.ok) {
    let errMsg = `Error HTTP ${res.status}`;
    try {
      const data = await res.json();
      errMsg = data.mensaje || data.error || errMsg;
    } catch {

    }
    // Lanza el error para que el try/catch del componente React lo muestre en pantalla
    throw new Error(errMsg);
  }

  // Si la respuesta viene en formato JSON, la convierte a objeto/arreglo JavaScript
  const contentType = res.headers.get('content-type') || '';
  if (contentType.includes('application/json')) {
    return res.json();
  }
  return res;
}

export const femApi = {

  // 3. PUENTE API (RF-01..RF-04): conecta React con EmpleadoController.java en /api
  listarCargos: () => request('/cargos'), // RF-02
  listarEmpleados: (q = '', incluirInactivos = false) =>
    request(`/empleados?q=${encodeURIComponent(q)}&incluirInactivos=${incluirInactivos}`), // RF-03
  crearEmpleado: (data) => request('/empleados', { method: 'POST', body: JSON.stringify(data) }), // RF-01 y RF-02
  cambiarEstadoEmpleado: (id, activo) =>
    request(`/empleados/${id}/estado`, { method: 'PATCH', body: JSON.stringify({ activo }) }), // RF-04

  // PUENTE API MÓDULO 3.2 (RF-05..RF-07): conecta React con FondoController.java
  listarAfiliaciones: () => request('/fondo/afiliaciones'), // RF-05 y RF-07: Lista afiliados y saldos
  afiliarEmpleado: (data) => request('/fondo/afiliaciones', { method: 'POST', body: JSON.stringify(data) }), // RF-05: Afiliar empleado
  registrarAporte: (data) => request('/fondo/aportes', { method: 'POST', body: JSON.stringify(data) }), // RF-06: Registrar aporte y sumar saldo
  estadoCuenta: (idEmpleado) => request(`/fondo/estado-cuenta/${idEmpleado}`), // RF-07: Consultar estado de cuenta

  // PUENTE API MÓDULO 3.3 (RF-08..RF-12): conecta React con PrestamoController.java
  listarTiposPrestamo: () => request('/prestamos/tipos'), // RF-08: Lista líneas de crédito
  actualizarTipoPrestamo: (idTipo, data) =>
    request(`/prestamos/tipos/${idTipo}`, { method: 'PUT', body: JSON.stringify(data) }), // RF-08: Parametriza topes y tasa
  listarPrestamos: () => request('/prestamos'), // Lista todos los préstamos
  simularCuota: (data) => request('/prestamos/simular-cuota', { method: 'POST', body: JSON.stringify(data) }), // RF-09: Calcula cuota mensual
  solicitarPrestamo: (data) => request('/prestamos', { method: 'POST', body: JSON.stringify(data) }), // RF-09..RF-11: Crea préstamo y plan
  obtenerPlanPagos: (idPrestamo) => request(`/prestamos/${idPrestamo}/plan-pagos`), // RF-11: Tabla de amortización
  marcarLibranza: (idPrestamo, descuentaNomina) =>
    request(`/prestamos/${idPrestamo}/libranza`, {
      method: 'PATCH',
      body: JSON.stringify({ descuentaNomina }),
    }), // RF-12: Activa/desactiva descuento por nómina

  descargarPdfPrestamo: async (idPrestamo) => {
    const res = await fetch(`${BASE}/prestamos/${idPrestamo}/pdf`);
    if (!res.ok) {
      let msg = 'No se pudo descargar el PDF';
      try {
        const data = await res.json();
        msg = data.mensaje || msg;
      } catch {}
      throw new Error(msg);
    }
    const blob = await res.blob();
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `pagare_prestamo_${idPrestamo}.pdf`;
    document.body.appendChild(a);
    a.click();
    a.remove();
    window.URL.revokeObjectURL(url);
  },

  listarActualizaciones: () => request('/firmas/actualizaciones'),
  solicitarActualizacion: (data) =>
    request('/firmas/actualizaciones', { method: 'POST', body: JSON.stringify(data) }),
  firmarActualizacion: (idActualizacion, codigoOtp) =>
    request(`/firmas/actualizaciones/${idActualizacion}/firmar`, {
      method: 'POST',
      body: JSON.stringify({ codigoOtp }),
    }),
  listarFirmasDocumento: (docTipo, refId) => request(`/firmas/documento/${docTipo}/${refId}`),
  enviarOtpPrestamo: (idPrestamo, firmante) =>
    request(`/firmas/prestamos/${idPrestamo}/enviar-otp`, {
      method: 'POST',
      body: JSON.stringify({ firmante }),
    }),
  firmarPrestamo: (idPrestamo, firmante, codigoOtp) =>
    request(`/firmas/prestamos/${idPrestamo}/firmar`, {
      method: 'POST',
      body: JSON.stringify({ firmante, codigoOtp }),
    }),

  generarNomina: (periodo) =>
    request('/nomina/generar', { method: 'POST', body: JSON.stringify({ periodo }) }),
  consultarNomina: (periodo) => request(`/nomina?periodo=${encodeURIComponent(periodo)}`),
  reportePrestamos: () => request('/reportes/prestamos'),
  reporteEndeudamiento: () => request('/reportes/endeudamiento'),
};

export const formatCOP = (val) =>
  new Intl.NumberFormat('es-CO', {
    style: 'currency',
    currency: 'COP',
    maximumFractionDigits: 0,
  }).format(Number(val || 0));
