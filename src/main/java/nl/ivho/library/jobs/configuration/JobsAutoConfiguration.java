package nl.ivho.library.jobs.configuration;

import nl.ivho.library.jobs.service.InternalJobExecutionService;
import nl.ivho.library.jobs.service.LocalJobExecutionService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

@AutoConfiguration
@ComponentScan(basePackages = "nl.ivho.library.jobs")
@EnableConfigurationProperties(JobsProperties.class)
public class JobsAutoConfiguration {

    @ConditionalOnProperty(name = "jobs.service.enabled", havingValue = "false")
    @Bean
    public InternalJobExecutionService jobExecutionService() {
        return new LocalJobExecutionService();
    }

}
