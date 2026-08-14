package org.example.backend.unit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.example.backend.service.impl.CreditServiceImpl;
import org.junit.jupiter.api.Test;

class CreditServiceTest {

    private final CreditServiceImpl creditService = new CreditServiceImpl();

    @Test
    void calculateLevelByScoreRange() {
        assertEquals("S", creditService.calculateLevel(120));
        assertEquals("A", creditService.calculateLevel(100));
        assertEquals("B", creditService.calculateLevel(80));
        assertEquals("C", creditService.calculateLevel(60));
        assertEquals("D", creditService.calculateLevel(59));
    }

    @Test
    void calculateCreditDeltaByRating() {
        assertEquals(1, creditService.deltaForRating(5));
        assertEquals(1, creditService.deltaForRating(4));
        assertEquals(0, creditService.deltaForRating(3));
        assertEquals(-5, creditService.deltaForRating(2));
        assertThrows(IllegalArgumentException.class, () -> creditService.deltaForRating(6));
    }
}
