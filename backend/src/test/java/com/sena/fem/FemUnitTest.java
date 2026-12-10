package com.sena.fem;

import com.sena.fem.service.PrestamoService;

import com.sena.fem.service.WhatsAppOtpService;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class FemUnitTest {

    @Test
    void calcularCuotaFrancesaCorrectamente() {

        PrestamoService service = new PrestamoService(null, null, null);

        BigDecimal cuota = service.calcularCuotaMensual(
                new BigDecimal("10000000"),
                new BigDecimal("1.20"),
                12
        );

        assertEquals(new BigDecimal("899754.33"), cuota);
    }

    @Test
    void generarOtpDe6Digitos() {

        WhatsAppOtpService wa = new WhatsAppOtpService();

        String otp = wa.generarOtp6Digitos();

        assertNotNull(otp);
        assertEquals(6, otp.length());
        assertTrue(otp.matches("\\d{6}"));
    }
}
