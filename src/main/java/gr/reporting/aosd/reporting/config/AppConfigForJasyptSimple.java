package gr.reporting.aosd.reporting.config;

import com.ulisesbocchio.jasyptspringboot.annotation.EnableEncryptableProperties;
import com.ulisesbocchio.jasyptspringboot.annotation.EncryptablePropertySource;
import com.ulisesbocchio.jasyptspringboot.annotation.EncryptablePropertySources;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableEncryptableProperties
@EncryptablePropertySources(value = {
        @EncryptablePropertySource("application-dev.properties"),
        @EncryptablePropertySource("application-prod.properties"),
        @EncryptablePropertySource("application-test.properties"),
        @EncryptablePropertySource("application-testd.properties"),
        @EncryptablePropertySource("application-dmatst.properties")
})
class AppConfigForJasyptSimple {

}