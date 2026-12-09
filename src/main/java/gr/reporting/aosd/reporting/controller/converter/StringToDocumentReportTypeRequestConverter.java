package gr.reporting.aosd.reporting.controller.converter;


import static gr.reporting.aosd.reporting.error.handling.ErrorMessage.JSON_PROCESSING_ERROR;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import gr.reporting.aosd.reporting.controller.request.ReportParametersItemsRequest;
import gr.reporting.aosd.reporting.error.handling.ReportingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.convert.converter.Converter;

@Slf4j
public class StringToDocumentReportTypeRequestConverter implements Converter<String, ReportParametersItemsRequest> {

    //todo maybe it is null
    @Override
    public ReportParametersItemsRequest convert(final String source) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            return objectMapper.readValue(source, ReportParametersItemsRequest.class);
        } catch (JsonProcessingException exception) {
            log.error(JSON_PROCESSING_ERROR.getError(source), exception);
            throw new ReportingException(INTERNAL_SERVER_ERROR, JSON_PROCESSING_ERROR, exception, source);
        }
    }
}