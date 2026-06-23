package com.importease.proyecto.service.aduanas;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RestrictionSeverityTest {

    @Test
    void reconoceEtiquetasModerasYLegadas() {
        assertEquals(RestrictionSeverity.CRITICAL, RestrictionSeverity.fromString("crítica"));
        assertEquals(RestrictionSeverity.CRITICAL, RestrictionSeverity.fromString("Critical / Prohibited"));
        assertEquals(RestrictionSeverity.PERMISSION_REQUIRED, RestrictionSeverity.fromString("permission required"));
        assertEquals(RestrictionSeverity.REQUIRES_REVIEW, RestrictionSeverity.fromString("requires review"));
    }

    @Test
    void exponeEtiquetasLegiblesEnEspañol() {
        assertEquals("crítica", RestrictionSeverity.CRITICAL.getLabel());
        assertEquals("requiere revisión", RestrictionSeverity.REQUIRES_REVIEW.getLabel());
    }
}
