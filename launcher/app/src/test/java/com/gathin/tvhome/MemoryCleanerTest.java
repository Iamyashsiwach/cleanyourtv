package com.gathin.tvhome;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class MemoryCleanerTest {
    @Test public void reportsTheMemoryThatCameBack() {
        assertEquals(96, MemoryCleaner.freedMb(346, 442));
    }

    @Test public void neverReportsANegativeAmount() {
        // Another app can grab memory while the kills settle; the button must not claim "-20 MB freed".
        assertEquals(0, MemoryCleaner.freedMb(442, 422));
        assertEquals(0, MemoryCleaner.freedMb(300, 300));
    }
}
