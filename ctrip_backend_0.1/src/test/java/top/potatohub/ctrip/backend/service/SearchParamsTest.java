package top.potatohub.ctrip.backend.service;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.*;

class SearchParamsTest {
    @Test
    void validatesOffsetsBeforeMultiplication() {
        assertEquals(20, SearchParams.offset(3, 10));
        assertThrows(ResponseStatusException.class, () -> SearchParams.offset(0, 10));
        assertThrows(ResponseStatusException.class, () -> SearchParams.offset(1, -1));
        assertThrows(ResponseStatusException.class, () -> SearchParams.offset(Integer.MAX_VALUE, 2));
    }

    @Test
    void distinguishesMissingDatesFromInvalidDates() {
        assertNull(SearchParams.date(null));
        assertNull(SearchParams.date(""));
        assertEquals("2024-02-29", SearchParams.date("2024-02-29").toString());
        assertThrows(ResponseStatusException.class, () -> SearchParams.date("2025-02-29"));
        assertThrows(ResponseStatusException.class, () -> SearchParams.date("2025-01-01extra"));
    }

    @Test
    void restrictsSortToKnownDirections() {
        assertEquals("ASC", SearchParams.direction("Asc"));
        assertEquals("DESC", SearchParams.direction(null));
        assertEquals("DESC", SearchParams.direction("other"));
    }
}
