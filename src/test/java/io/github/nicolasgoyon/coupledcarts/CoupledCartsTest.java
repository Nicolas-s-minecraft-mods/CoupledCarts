package io.github.nicolasgoyon.coupledcarts;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CoupledCartsTest {
    @Test
    void modIdIsCoupledcarts() {
        assertEquals("coupledcarts", CoupledCarts.MOD_ID);
    }
}
