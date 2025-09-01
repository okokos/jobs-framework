package nl.ivho.library.jobs.client.feign;

import nl.ivho.library.keycloak.feign.config.client.KeycloakFeignConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class JobsServiceClientConfigurationTest {

    @Mock
    private OAuth2AuthorizedClientService authorizedClientService;

    @Mock
    private ClientRegistrationRepository clientRegistrationRepository;

    @Test
    @DisplayName("Constructor maakt een geldige instance aan zonder exceptions")
    void constructor_createsInstance() {
        // act
        JobsServiceClientConfiguration cfg =
                new JobsServiceClientConfiguration(authorizedClientService, clientRegistrationRepository);

        // assert
        assertThat(cfg).isNotNull();
        assertThat(cfg).isInstanceOf(KeycloakFeignConfig.class);
    }
}
