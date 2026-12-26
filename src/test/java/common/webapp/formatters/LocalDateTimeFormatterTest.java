package common.webapp.formatters;

import static org.junit.jupiter.api.Assertions.*;

import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import org.junit.jupiter.api.Test;

class LocalDateTimeFormatterTest {

    @Test
    void testPrint() {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm");
        LocalDateTimeFormatter formatter = new LocalDateTimeFormatter(dateTimeFormatter, true);
        LocalDateTime now = LocalDateTime.now();

        assertEquals(now.format(dateTimeFormatter), formatter.print(now, Locale.getDefault()));
    }

    @Test
    void testParseAllowEmpty() throws ParseException {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm");
        LocalDateTimeFormatter formatter = new LocalDateTimeFormatter(dateTimeFormatter, true);
        LocalDateTime now = LocalDateTime.now();

        assertNull(formatter.parse(null, Locale.getDefault()));
        assertNull(formatter.parse("", Locale.getDefault()));

        LocalDateTime parsed = formatter.parse(now.format(dateTimeFormatter), Locale.getDefault());
        assertEquals(now.format(dateTimeFormatter), parsed.format(dateTimeFormatter));
    }

    @Test
    void testPrintNull() {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm");
        LocalDateTimeFormatter formatter = new LocalDateTimeFormatter(dateTimeFormatter, true);

        assertEquals("", formatter.print(null, Locale.getDefault()));
    }

    @Test
    void testParseInvalidDate() {
        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm");
        LocalDateTimeFormatter formatter = new LocalDateTimeFormatter(dateTimeFormatter, false);

        assertThrows(ParseException.class, () -> formatter.parse("Invalid Date", Locale.getDefault()));
    }
}
