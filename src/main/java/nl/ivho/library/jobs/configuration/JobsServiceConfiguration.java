package nl.ivho.library.jobs.configuration;

import nl.ivho.library.jobs.client.JobsServiceClient;
import nl.ivho.library.jobs.client.feign.JobsServiceFeignClient;
import nl.ivho.library.jobs.mapper.JobExecutionMapper;
import nl.ivho.library.jobs.service.InternalJobExecutionService;
import nl.ivho.library.jobs.service.JobExecutionService;
import nl.ivho.library.jobs.service.RemoteJobExecutionService;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@ConditionalOnProperty(name = "jobs.service.enabled", havingValue = "true", matchIfMissing = true)
@Configuration
@EnableFeignClients(basePackages = "nl.ivho.library.jobs.client")
public class JobsServiceConfiguration {

    @Bean
    public InternalJobExecutionService jobExecutionService(JobsServiceClient jobsServiceClient, JobExecutionMapper jobExecutionMapper) {
        return new RemoteJobExecutionService(jobsServiceClient, jobExecutionMapper);
    }

    @Bean
    public JobsServiceClient jobsServiceClient(JobsServiceFeignClient feign) {
        return new JobsServiceClient(feign);
    }

}
