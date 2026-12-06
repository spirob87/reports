package gr.reporting.aosd.reporting.config;

import gr.reporting.aosd.reporting.entities.SimpleReportType;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@EntityScan(basePackageClasses = {SimpleReportType.class})
class DbConfiguration {

}
