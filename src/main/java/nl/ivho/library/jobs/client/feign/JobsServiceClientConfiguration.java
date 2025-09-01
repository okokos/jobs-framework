package nl.ivho.library.jobs.client.feign;

import nl.ivho.library.keycloak.feign.config.client.KeycloakFeignConfig;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;

public class JobsServiceClientConfiguration extends KeycloakFeignConfig {

    public JobsServiceClientConfiguration(OAuth2AuthorizedClientService oAuth2AuthorizedClientService, ClientRegistrationRepository clientRegistrationRepository) {
        super(oAuth2AuthorizedClientService, clientRegistrationRepository);
    }

}
