package nl.ivho.library.jobs.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ConcurrencyPolicyTest {

    @Test
    void invalid() {
        assertThrows(IllegalArgumentException.class, () -> ConcurrencyPolicy.of(-1, null));
    }

}