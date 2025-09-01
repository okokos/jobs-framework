package nl.ivho.library.jobs.client;

import lombok.RequiredArgsConstructor;
import nl.ivho.library.jobs.client.feign.JobsServiceFeignClient;
import nl.ivho.services.jobs.api.gen.model.*;

@RequiredArgsConstructor
public class JobsServiceClient {

    private final JobsServiceFeignClient feign;

    public JobExecutionPage getJobExecutions(int pageNumber, int pageSize, JobExecutionSearchCriteria searchCriteria) {
        return feign.getJobExecutions(pageNumber, pageSize, searchCriteria).getBody();
    }

    public JobExecution getJobExecution(long id) {
        return feign.getJobExecution(id).getBody();
    }

    public Long create(JobExecutionCreateRequest request) {
        return feign.create(request).getBody();
    }

    public void finish(JobExecutionFinishRequest request) {
        feign.finish(request);
    }

    public void message(JobExecutionMessageRequest request) {
        feign.message(request);
    }

    public String getJobName(long jobExecutionId) {
        return feign.getJobName(jobExecutionId).getBody();
    }

}
