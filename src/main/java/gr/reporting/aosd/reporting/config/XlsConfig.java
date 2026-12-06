package gr.reporting.aosd.reporting.config;

import static org.jxls.util.JxlsHelper.getInstance;

import org.jxls.util.JxlsHelper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class XlsConfig {

    @Bean
    JxlsHelper xlsInstance() {
        return getInstance();
    }

}