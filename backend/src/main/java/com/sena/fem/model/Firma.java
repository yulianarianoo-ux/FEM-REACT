package com.sena.fem.model;

import java.time.LocalDateTime;

public class Firma {

    private Integer idFirma;

    private String docTipo;

    private Integer referenciaId;

    private String firmante;

    private String codigoOtp;

    private Integer intentosFallidos;

    private LocalDateTime enviadoEl;

    private LocalDateTime firmadoEl;

    private String estado;

    public Integer getIdFirma() { return idFirma; }

    public void setIdFirma(Integer idFirma) { this.idFirma = idFirma; }

    public String getDocTipo() { return docTipo; }

    public void setDocTipo(String docTipo) { this.docTipo = docTipo; }

    public Integer getReferenciaId() { return referenciaId; }

    public void setReferenciaId(Integer referenciaId) { this.referenciaId = referenciaId; }

    public String getFirmante() { return firmante; }

    public void setFirmante(String firmante) { this.firmante = firmante; }

    public String getCodigoOtp() { return codigoOtp; }

    public void setCodigoOtp(String codigoOtp) { this.codigoOtp = codigoOtp; }

    public Integer getIntentosFallidos() { return intentosFallidos; }

    public void setIntentosFallidos(Integer intentosFallidos) { this.intentosFallidos = intentosFallidos; }

    public LocalDateTime getEnviadoEl() { return enviadoEl; }

    public void setEnviadoEl(LocalDateTime enviadoEl) { this.enviadoEl = enviadoEl; }

    public LocalDateTime getFirmadoEl() { return firmadoEl; }

    public void setFirmadoEl(LocalDateTime firmadoEl) { this.firmadoEl = firmadoEl; }

    public String getEstado() { return estado; }

    public void setEstado(String estado) { this.estado = estado; }
}
