package top.potatohub.ctrip.backend.service;

import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

final class SearchParams {
    private SearchParams() {}

    static int offset(int page, int size) {
        if (page < 1 || size < 1 || (long) (page - 1) * size > Integer.MAX_VALUE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid pagination");
        }
        return (page - 1) * size;
    }

    static Date date(String input) {
        if (input == null || input.isEmpty()) {
            return null;
        }
        try {
            return Date.valueOf(LocalDate.parse(input));
        } catch (DateTimeParseException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Expected yyyy-MM-dd", ex);
        }
    }

    static String direction(String input) {
        return "asc".equalsIgnoreCase(input) ? "ASC" : "DESC";
    }
}
