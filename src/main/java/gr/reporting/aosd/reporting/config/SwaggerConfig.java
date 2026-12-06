package gr.reporting.aosd.reporting.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import static java.util.Arrays.asList;

//@Profile({"!prod"}) todo why
@Configuration
class SwaggerConfig {

    private static final String SERVER_URL_IN_DEVELOPMENT_ENVIRONMENT = "Server URL in Development environment";
    private static final String SERVER_URL_IN_PRODUCTION_ENVIRONMENT = "Server URL in Production environment";
    private static final String VERSION_SWAGGER = "0.0.1";
    private static final String A_REST_API_TO_MANAGE_REPORTING = "A REST API to manage Reporting";
    private static final String HTTP_SWAGGER_IO_TERMS = "http://swagger.io/terms/";
    private static final String HTTPS_OPENSOURCE_ORG_LICENSES_MIT = "https://opensource.org/licenses/MIT";

    @Value("${reporting.openapi.dev-url}")
    private String devUrl;
    @Value("${reporting.openapi.prod-url}")
    private String prodUrl;

    @Bean
    @Profile("dev")
    OpenAPI customOpenAPI(final Contact contact) {
        Server devServer = new Server();
        devServer.setUrl(devUrl);
        devServer.setDescription(SERVER_URL_IN_DEVELOPMENT_ENVIRONMENT);

        Server prodServer = new Server();
        prodServer.setUrl(prodUrl);
        prodServer.setDescription(SERVER_URL_IN_PRODUCTION_ENVIRONMENT);

        return new OpenAPI().info(new Info()
                .title("Reporting System in DEV environment")
                .version(VERSION_SWAGGER)
                .description(A_REST_API_TO_MANAGE_REPORTING)
                .termsOfService(HTTP_SWAGGER_IO_TERMS)
                .license(new License().name("MIT")
                        .url(HTTPS_OPENSOURCE_ORG_LICENSES_MIT))
                .contact(contact)
        ).servers(asList(devServer, prodServer));
    }

    @Bean
    @Profile("test")
    OpenAPI customTestOpenAPI(final Contact contact) {
        Server devServer = new Server();
        devServer.setUrl(devUrl);
        devServer.setDescription(SERVER_URL_IN_DEVELOPMENT_ENVIRONMENT);

        Server prodServer = new Server();
        prodServer.setUrl(prodUrl);
        prodServer.setDescription(SERVER_URL_IN_PRODUCTION_ENVIRONMENT);

        return new OpenAPI().info(new Info()
                .title("Reporting System in TEST environment")
                .version(VERSION_SWAGGER)
                .description(A_REST_API_TO_MANAGE_REPORTING)
                .termsOfService(HTTP_SWAGGER_IO_TERMS)
                .license(new License().name("MIT")
                        .url(HTTPS_OPENSOURCE_ORG_LICENSES_MIT))
                .contact(contact)
        ).servers(asList(devServer, prodServer));
    }

    @Bean
    @Profile("uat")
    OpenAPI customUATOpenAPI(final Contact contact) {
        Server devServer = new Server();
        devServer.setUrl(devUrl);
        devServer.setDescription(SERVER_URL_IN_DEVELOPMENT_ENVIRONMENT);

        Server prodServer = new Server();
        prodServer.setUrl(prodUrl);
        prodServer.setDescription(SERVER_URL_IN_PRODUCTION_ENVIRONMENT);

        return new OpenAPI().info(new Info()
                .title("Reporting System in UAT environment")
                .version(VERSION_SWAGGER)
                .description(A_REST_API_TO_MANAGE_REPORTING)
                .termsOfService(HTTP_SWAGGER_IO_TERMS)
                .license(new License().name("MIT")
                        .url(HTTPS_OPENSOURCE_ORG_LICENSES_MIT))
                .contact(contact)
        ).servers(asList(devServer, prodServer));
    }

    @Bean
    @Profile("prod")
    OpenAPI customProdOpenAPI(final Contact contact) {
        Server devServer = new Server();
        devServer.setUrl(devUrl);
        devServer.setDescription(SERVER_URL_IN_DEVELOPMENT_ENVIRONMENT);

        Server prodServer = new Server();
        prodServer.setUrl(prodUrl);
        prodServer.setDescription(SERVER_URL_IN_PRODUCTION_ENVIRONMENT);

        return new OpenAPI().info(new Info()
                .title("Reporting System in PROD environment")
                .version(VERSION_SWAGGER)
                .description(A_REST_API_TO_MANAGE_REPORTING)
                .termsOfService(HTTP_SWAGGER_IO_TERMS)
                .license(new License().name("MIT")
                        .url(HTTPS_OPENSOURCE_ORG_LICENSES_MIT))
                .contact(contact)
        ).servers(asList(devServer, prodServer));
    }

    @Bean
    Contact contact() {
        Contact contact = new Contact();
        contact.setName("Spyros Bilis");
        contact.setName("smpillis@gmail.com");
        return contact;
    }
}
