package com.mycompany.myapp.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.OAuthFlow;
import io.swagger.v3.oas.models.security.OAuthFlows;
import io.swagger.v3.oas.models.security.Scopes;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import tech.jhipster.config.JHipsterConstants;
import tech.jhipster.config.JHipsterProperties;
import tech.jhipster.config.apidoc.customizer.JHipsterOpenApiCustomizer;

@Configuration
@Profile(JHipsterConstants.SPRING_PROFILE_API_DOCS)
public class OpenApiConfiguration {

    public static final String API_FIRST_PACKAGE = "com.mycompany.myapp.web.api";

    @Bean
    public OpenAPI customOpenAPI(
        JHipsterProperties jHipsterProperties,
        @Value("${spring.security.oauth2.client.provider.oidc.issuer-uri}") String issuerUri
    ) {
        JHipsterProperties.ApiDocs apiDocs = jHipsterProperties.getApiDocs();
        final String securitySchemeName = "oauth2";

        return new OpenAPI()
            .info(
                new Info()
                    .title(apiDocs.getTitle())
                    .description(apiDocs.getDescription())
                    .version(apiDocs.getVersion())
                    .contact(new Contact().name(apiDocs.getContactName()).url(apiDocs.getContactUrl()).email(apiDocs.getContactEmail()))
                    .license(new License().name(apiDocs.getLicense()).url(apiDocs.getLicenseUrl()))
            )
            .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
            .components(
                new Components()
                    .addSecuritySchemes(
                        securitySchemeName,
                        new SecurityScheme()
                            .type(SecurityScheme.Type.OAUTH2)
                            .description("OAuth2 authentication với Keycloak")
                            .flows(
                                new OAuthFlows()
                                    .authorizationCode(
                                        new OAuthFlow()
                                            .authorizationUrl(issuerUri + "/protocol/openid-connect/auth")
                                            .tokenUrl(issuerUri + "/protocol/openid-connect/token")
                                            .scopes(
                                                new Scopes()
                                                    .addString("openid", "OpenID Connect")
                                                    .addString("profile", "Thông tin hồ sơ người dùng")
                                                    .addString("email", "Email người dùng")
                                                    .addString("jhipster", "JHipster specific claims")
                                            )
                                    )
                            )
                    )
            );
    }

    @Bean
    @ConditionalOnMissingBean(name = "apiFirstGroupedOpenAPI")
    public GroupedOpenApi apiFirstGroupedOpenAPI(
        JHipsterOpenApiCustomizer jhipsterOpenApiCustomizer,
        JHipsterProperties jHipsterProperties
    ) {
        JHipsterProperties.ApiDocs properties = jHipsterProperties.getApiDocs();
        return GroupedOpenApi
            .builder()
            .group("openapi")
            .addOpenApiCustomiser(jhipsterOpenApiCustomizer)
            .packagesToScan(API_FIRST_PACKAGE)
            .pathsToMatch(properties.getDefaultIncludePattern())
            .build();
    }
}
