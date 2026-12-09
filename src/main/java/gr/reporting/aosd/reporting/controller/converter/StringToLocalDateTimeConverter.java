package gr.reporting.aosd.reporting.controller.converter;

import static java.time.LocalDateTime.parse;
import static java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME;

import java.time.LocalDateTime;
import org.springframework.core.convert.converter.Converter;

public class StringToLocalDateTimeConverter implements Converter<String, LocalDateTime> {

    //TODO chekc for null values
    @Override
    public LocalDateTime convert(String source) {
        return parse(source, ISO_LOCAL_DATE_TIME);
    }
}