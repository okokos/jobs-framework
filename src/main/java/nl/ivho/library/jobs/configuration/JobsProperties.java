package nl.ivho.library.jobs.configuration;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "jobs")
@Getter
@Setter
public class JobsProperties {

    private Service service;

    @Getter
    @Setter
    public static class Service {
        private boolean enabled = true;
        private String url = "http://localhost:8080";
        private String username;
        private String password;
    }

}
