package gr.reporting.aosd.reporting.config;

import gr.reporting.aosd.reporting.controller.converter.StringToDocumentReportTypeRequestConverter;
import gr.reporting.aosd.reporting.controller.converter.StringToLocalDateTimeConverter;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
class WebConfig implements WebMvcConfigurer {

    @Override
    public void addFormatters(final FormatterRegistry registry) {
        registry.addConverter(new StringToLocalDateTimeConverter());
        registry.addConverter(new StringToDocumentReportTypeRequestConverter());
    }
}
