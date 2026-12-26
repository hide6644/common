package common.webapp.formatters;

import java.text.ParseException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

import org.springframework.format.Formatter;
import org.springframework.util.StringUtils;

import lombok.AllArgsConstructor;

/**
 * ユーザが入力した日時文字列とLocalDateTimeを相互変換するFormatterクラス.
 */
@AllArgsConstructor
public class LocalDateTimeFormatter implements Formatter<LocalDateTime> {

    /** 日付/時間オブジェクトの出力および解析のためのフォーマッタ */
    private final DateTimeFormatter dateTimeFormat;

    /** 空文字を許可 */
    private final boolean allowEmpty;

    /**
     * {@inheritDoc}
     */
    @Override
    public String print(LocalDateTime object, Locale locale) {
        if (object == null) {
            return "";
        }
        return object.format(dateTimeFormat);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public LocalDateTime parse(String text, Locale locale) throws ParseException {
        if (allowEmpty && !StringUtils.hasText(text)) {
            return null;
        }
        try {
            return LocalDateTime.parse(text, dateTimeFormat);
        } catch (DateTimeParseException e) {
            var parseException = new ParseException("Could not parse date: " + e.getMessage(), e.getErrorIndex());
            parseException.initCause(e);
            throw parseException;
        }
    }
}
