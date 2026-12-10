package com.sena.fem.service;

import com.sena.fem.exception.RecursoNoEncontradoException;
import com.sena.fem.exception.ReglaNegocioException;

import com.sena.fem.model.ActualizacionEmpleado;
import com.sena.fem.model.Empleado;
import com.sena.fem.model.Firma;
import com.sena.fem.model.Prestamo;

import com.sena.fem.repository.EmpleadoRepository;
import com.sena.fem.repository.FirmaRepository;
import com.sena.fem.repository.PrestamoRepository;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * PARA QUÉ SIRVE ESTA CLASE (FirmaService.java):
 * Orquesta todo el flujo de firmas digitales OTP por WhatsApp (Sección 7, RF-13..RF-20).
 *
 * QUÉ HACE:
 * 1. Actualización de datos (RF-13..RF-16): deja el cambio "pendiente de firma", envía OTP al empleado
 *    y solo aplica los datos en MySQL cuando el empleado firma con un OTP válido.
 * 2. Préstamos (RF-17..RF-20): exige doble firma (primero empleado, luego gerente); solo cuando
 *    ambas están en estado "firmado", cambia el préstamo a APROBADO.
 * 3. Valida vigencia de 10 minutos, código correcto y máximo 3 intentos fallidos (reenvía nuevo OTP).
 */
@Service
public class FirmaService {

    private static final long MINUTOS_VIGENCIA_OTP = 10;

    private static final int MAX_INTENTOS_FALLIDOS = 3;

    private final FirmaRepository firmaRepo;
    private final EmpleadoRepository empleadoRepo;
    private final PrestamoRepository prestamoRepo;
    private final WhatsAppOtpService whatsappService;

    @Value("${fem.gerente.nombre:Esmeralda Riaño}")
    private String gerenteNombre;

    @Value("${fem.gerente.celular:573102001003}")
    private String gerenteCelular;

    public FirmaService(FirmaRepository firmaRepo, EmpleadoRepository empleadoRepo,
                        PrestamoRepository prestamoRepo, WhatsAppOtpService whatsappService) {
        this.firmaRepo = firmaRepo;
        this.empleadoRepo = empleadoRepo;
        this.prestamoRepo = prestamoRepo;
        this.whatsappService = whatsappService;
    }

    public List<ActualizacionEmpleado> listarActualizaciones() {
        return firmaRepo.listarActualizaciones();
    }

    public List<Firma> listarFirmasDocumento(String docTipo, Integer referenciaId) {
        return firmaRepo.listarFirmasDocumento(docTipo, referenciaId);
    }

    @Transactional
    public Map<String, Object> solicitarActualizacionDatos(ActualizacionEmpleado req) {

        Empleado actual = empleadoRepo.buscarPorId(req.getIdEmpleado())
                .orElseThrow(() -> new RecursoNoEncontradoException("Empleado no encontrado"));

        if (req.getCelularNuevo() != null && !req.getCelularNuevo().isBlank()
                && empleadoRepo.existeCelular(req.getCelularNuevo().trim(), actual.getIdEmpleado())) {
            throw new ReglaNegocioException("El nuevo celular ya pertenece a otro empleado");
        }

        req.setNombresNuevo(req.getNombresNuevo() != null ? req.getNombresNuevo() : actual.getNombres());
        req.setApellidosNuevo(req.getApellidosNuevo() != null ? req.getApellidosNuevo() : actual.getApellidos());
        req.setCelularNuevo(req.getCelularNuevo() != null ? req.getCelularNuevo().trim() : actual.getCelular());
        req.setCorreoNuevo(req.getCorreoNuevo() != null ? req.getCorreoNuevo() : actual.getCorreo());
        req.setDireccionNueva(req.getDireccionNueva() != null ? req.getDireccionNueva() : actual.getDireccion());
        req.setCargoIdNuevo(req.getCargoIdNuevo() != null ? req.getCargoIdNuevo() : actual.getCargoId());
        req.setSalarioNuevo(req.getSalarioNuevo() != null ? req.getSalarioNuevo() : actual.getSalario());

        Integer idActualizacion = firmaRepo.crearActualizacion(req);
        ActualizacionEmpleado guardada = firmaRepo.buscarActualizacionPorId(idActualizacion).orElseThrow();

        Map<String, Object> envio = generarYEnviarOtp(
                "actualizacion_datos", idActualizacion, "empleado",
                actual.getCelular(), actual.getNombres() + " " + actual.getApellidos(),
                "actualización de datos personales");

        Map<String, Object> resp = new HashMap<>(envio);
        resp.put("actualizacion", guardada);
        return resp;
    }

    @Transactional
    public Map<String, Object> firmarActualizacionDatos(Integer idActualizacion, String codigoIngresado) {

        ActualizacionEmpleado act = firmaRepo.buscarActualizacionPorId(idActualizacion)
                .orElseThrow(() -> new RecursoNoEncontradoException("Solicitud de actualización no encontrada"));

        if ("aplicado".equalsIgnoreCase(act.getEstado())) {
            throw new ReglaNegocioException("Esta actualización ya fue firmada y aplicada");
        }

        Empleado emp = empleadoRepo.buscarPorId(act.getIdEmpleado())
                .orElseThrow(() -> new RecursoNoEncontradoException("Empleado no encontrado"));

        Map<String, Object> resultadoValidacion = validarYRegistrarFirma(
                "actualizacion_datos", idActualizacion, "empleado",
                codigoIngresado, emp.getCelular(), emp.getNombres() + " " + emp.getApellidos(),
                "actualización de datos personales");

        if (Boolean.TRUE.equals(resultadoValidacion.get("firmado"))) {
            emp.setNombres(act.getNombresNuevo());
            emp.setApellidos(act.getApellidosNuevo());
            emp.setCelular(act.getCelularNuevo());
            emp.setCorreo(act.getCorreoNuevo());
            emp.setDireccion(act.getDireccionNueva());
            emp.setCargoId(act.getCargoIdNuevo());
            emp.setSalario(act.getSalarioNuevo());
            empleadoRepo.actualizar(emp);
            firmaRepo.marcarActualizacionAplicada(idActualizacion);
            resultadoValidacion.put("mensaje", "Firma válida. Los datos del empleado han sido actualizados.");
        }
        return resultadoValidacion;
    }

    public Map<String, Object> enviarOtpPrestamo(Integer idPrestamo, String firmante) {

        Prestamo p = prestamoRepo.buscarPorId(idPrestamo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Préstamo no encontrado"));

        if (!"empleado".equals(firmante) && !"gerente".equals(firmante)) {
            throw new ReglaNegocioException("Firmante inválido. Debe ser 'empleado' o 'gerente'");
        }

        if ("aprobado".equalsIgnoreCase(p.getEstado()) || "en_pago".equalsIgnoreCase(p.getEstado()) || "pagado".equalsIgnoreCase(p.getEstado())) {
            throw new ReglaNegocioException("El préstamo ya se encuentra aprobado y firmado");
        }

        if ("gerente".equals(firmante)) {
            boolean empleadoFirmo = firmaRepo.buscarUltimaFirma("prestamo", idPrestamo, "empleado")
                    .map(f -> "firmado".equalsIgnoreCase(f.getEstado()))
                    .orElse(false);
            if (!empleadoFirmo) {
                throw new ReglaNegocioException("Primero debe firmar el empleado antes de enviar el código a la gerente");
            }
            return generarYEnviarOtp("prestamo", idPrestamo, "gerente",
                    gerenteCelular, gerenteNombre, "aprobación de préstamo #" + idPrestamo);
        }

        return generarYEnviarOtp("prestamo", idPrestamo, "empleado",
                p.getEmpleadoCelular(), p.getEmpleadoNombre(), "pagaré de préstamo #" + idPrestamo);
    }

    @Transactional
    public Map<String, Object> firmarPrestamo(Integer idPrestamo, String firmante, String codigoIngresado) {

        Prestamo p = prestamoRepo.buscarPorId(idPrestamo)
                .orElseThrow(() -> new RecursoNoEncontradoException("Préstamo no encontrado"));

        if (!"empleado".equals(firmante) && !"gerente".equals(firmante)) {
            throw new ReglaNegocioException("Firmante inválido");
        }

        String celular = "gerente".equals(firmante) ? gerenteCelular : p.getEmpleadoCelular();
        String nombre = "gerente".equals(firmante) ? gerenteNombre : p.getEmpleadoNombre();

        Map<String, Object> resultado = validarYRegistrarFirma(
                "prestamo", idPrestamo, firmante, codigoIngresado,
                celular, nombre, "préstamo #" + idPrestamo);

        if (Boolean.TRUE.equals(resultado.get("firmado"))) {
            boolean firmaEmpleadoOk = firmaRepo.buscarUltimaFirma("prestamo", idPrestamo, "empleado")
                    .map(f -> "firmado".equalsIgnoreCase(f.getEstado()))
                    .orElse(false);
            boolean firmaGerenteOk = firmaRepo.buscarUltimaFirma("prestamo", idPrestamo, "gerente")
                    .map(f -> "firmado".equalsIgnoreCase(f.getEstado()))
                    .orElse(false);

            if (firmaEmpleadoOk && firmaGerenteOk) {
                prestamoRepo.actualizarEstado(idPrestamo, "aprobado");
                resultado.put("prestamoAprobado", true);
                resultado.put("mensaje", "Doble firma completada (Empleado y Gerente). El préstamo #" + idPrestamo + " ha quedado APROBADO.");
            } else {
                resultado.put("prestamoAprobado", false);
                resultado.put("mensaje", "Firma de " + firmante + " registrada correctamente. Falta la firma de la gerente para aprobar.");
            }
        }
        return resultado;
    }

    // Sección 7 (Paso 2): Genera OTP de 6 dígitos, lo guarda en tabla 'firma' con enviado_el = ahora() y envía por WhatsApp
    private Map<String, Object> generarYEnviarOtp(String docTipo, Integer referenciaId, String firmante,
                                                  String celular, String nombre, String concepto) {

        firmaRepo.buscarUltimaFirma(docTipo, referenciaId, firmante).ifPresent(anterior -> {
            if ("pendiente".equalsIgnoreCase(anterior.getEstado())) {
                firmaRepo.marcarEstado(anterior.getIdFirma(), "vencido", null);
            }
        });

        String codigo = whatsappService.generarOtp6Digitos();
        Firma f = new Firma();
        f.setDocTipo(docTipo);
        f.setReferenciaId(referenciaId);
        f.setFirmante(firmante);
        f.setCodigoOtp(codigo);
        f.setEnviadoEl(LocalDateTime.now());
        Integer idFirma = firmaRepo.crearFirma(f);

        String modoEnvio = whatsappService.enviarCodigo(celular, nombre, codigo, concepto);

        Map<String, Object> resp = new HashMap<>();
        resp.put("idFirma", idFirma);
        resp.put("docTipo", docTipo);
        resp.put("referenciaId", referenciaId);
        resp.put("firmante", firmante);
        resp.put("destinatario", nombre);
        resp.put("celular", celular);
        resp.put("modoEnvio", modoEnvio);
        resp.put("codigoSimulado", "SIMULADO".equals(modoEnvio) ? codigo : null);
        resp.put("expiraEnMinutos", MINUTOS_VIGENCIA_OTP);
        return resp;
    }

    // Sección 7 (Pasos 3 y 4): Valida código correcto, vigencia <= 10 min y registra firma con fecha/hora
    private Map<String, Object> validarYRegistrarFirma(String docTipo, Integer referenciaId, String firmante,
                                                       String codigoIngresado, String celular, String nombre, String concepto) {

        if (codigoIngresado == null || codigoIngresado.isBlank()) {
            throw new ReglaNegocioException("Debe ingresar el código OTP recibido por WhatsApp");
        }

        Firma firma = firmaRepo.buscarUltimaFirma(docTipo, referenciaId, firmante)
                .orElseThrow(() -> new ReglaNegocioException("No se ha enviado ningún código OTP para este documento y firmante"));

        if ("firmado".equalsIgnoreCase(firma.getEstado())) {
            throw new ReglaNegocioException("Este documento ya fue firmado por " + firmante);
        }
        if ("vencido".equalsIgnoreCase(firma.getEstado())) {
            throw new ReglaNegocioException("El código OTP está vencido. Por favor solicite el envío de un nuevo código.");
        }

        long minutosTranscurridos = Duration.between(firma.getEnviadoEl(), LocalDateTime.now()).toMinutes();
        if (minutosTranscurridos >= MINUTOS_VIGENCIA_OTP) {
            firmaRepo.marcarEstado(firma.getIdFirma(), "vencido", null);
            throw new ReglaNegocioException("Código vencido (superó los 10 minutos de vigencia). Solicite un nuevo código por WhatsApp.");
        }

        if (!firma.getCodigoOtp().equals(codigoIngresado.trim())) {
            firmaRepo.incrementarIntentos(firma.getIdFirma());
            int intentosActuales = firma.getIntentosFallidos() + 1;

            if (intentosActuales >= MAX_INTENTOS_FALLIDOS) {
                firmaRepo.marcarEstado(firma.getIdFirma(), "vencido", null);
                Map<String, Object> reenvio = generarYEnviarOtp(docTipo, referenciaId, firmante, celular, nombre, concepto);
                reenvio.put("firmado", false);
                reenvio.put("reenviado", true);
                reenvio.put("mensaje", "Código incorrecto (3 intentos fallidos). Por seguridad se invalidó el código anterior y se reenvió un nuevo OTP por WhatsApp.");
                return reenvio;
            }

            throw new ReglaNegocioException("Código OTP incorrecto. Intento " + intentosActuales + " de " + MAX_INTENTOS_FALLIDOS + ".");
        }

        firmaRepo.marcarEstado(firma.getIdFirma(), "firmado", LocalDateTime.now());
        Map<String, Object> ok = new HashMap<>();
        ok.put("firmado", true);
        ok.put("idFirma", firma.getIdFirma());
        ok.put("firmadoEl", LocalDateTime.now().toString());
        return ok;
    }
}
