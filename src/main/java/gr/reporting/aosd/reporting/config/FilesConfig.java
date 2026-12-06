package gr.reporting.aosd.reporting.config;

import org.apache.commons.compress.archivers.ArchiveStreamFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class FilesConfig {

    @Bean
    ArchiveStreamFactory archiveStreamFactory() {
        return new ArchiveStreamFactory();
    }

}
