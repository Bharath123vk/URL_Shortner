package com.linkvault.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class Base62EncoderTest {

    @Test
    void encodeConvertsIdsToExpectedBase62Strings() {
        assertEquals("0", Base62Encoder.encode(0L));
        assertEquals("1", Base62Encoder.encode(1L));
        assertEquals("a", Base62Encoder.encode(10L));
        assertEquals("Z", Base62Encoder.encode(61L));
        assertEquals("10", Base62Encoder.encode(62L));
        assertEquals("21", Base62Encoder.encode(125L));
        assertEquals("aZl8N0y58M7", Base62Encoder.encode(Long.MAX_VALUE));
    }

    @Test
    void decodeRoundTripsEncodedIds() {
        long[] ids = {0L, 1L, 10L, 61L, 62L, 125L, 987654321L, Long.MAX_VALUE};
        for (long id : ids) {
            assertEquals(id, Base62Encoder.decode(Base62Encoder.encode(id)));
        }
    }

    @Test
    void encodeRejectsNegativeIds() {
        assertThrows(IllegalArgumentException.class, () -> Base62Encoder.encode(-1L));
    }

    @Test
    void decodeRejectsInvalidInputs() {
        assertThrows(IllegalArgumentException.class, () -> Base62Encoder.decode(null));
        assertThrows(IllegalArgumentException.class, () -> Base62Encoder.decode(""));
        assertThrows(IllegalArgumentException.class, () -> Base62Encoder.decode("abc-123"));
    }
}
