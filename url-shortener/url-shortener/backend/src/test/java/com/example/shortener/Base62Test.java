package com.example.shortener;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class Base62Test {
    @Test
    void roundTrips() {
        for (long id : new long[]{0, 1, 61, 62, 100_000_000L, Long.MAX_VALUE / 2}) {
            assertEquals(id, Base62.decode(Base62.encode(id)));
        }
    }

    @Test
    void knownValues() {
        assertEquals("1", Base62.encode(1));
        assertEquals("z", Base62.encode(61));
        assertEquals("10", Base62.encode(62));
    }

    @Test
    void rejectsBadInput() {
        assertThrows(IllegalArgumentException.class, () -> Base62.decode("ab-c"));
        assertThrows(IllegalArgumentException.class, () -> Base62.decode(""));
    }
}
