package nl.ivho.library.jobs.service;

import lombok.RequiredArgsConstructor;
import nl.ivho.library.jobs.client.JobsServiceClient;
import nl.ivho.library.jobs.mapper.JobExecutionMapper;
import nl.ivho.library.jobs.model.JobExecution;
import nl.ivho.services.jobs.api.gen.model.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

import static java.util.Optional.ofNullable;

@RequiredArgsConstructor
public class RemoteJobExecutionService extends MessagingJobExecutionService {

    private final JobsServiceClient client;
    private final JobExecutionMapper mapper;

    @Override
    public long create(String name) {
        return client.create(new JobExecutionCreateRequest().jobName(name));
    }

    @Override
    protected void message(long jobExecutionId, String message) {
        client.message(
            new JobExecutionMessageRequest().jobExecutionId(jobExecutionId)
                .message(ofNullable(message).map(s -> s.substring(0, Math.min(s.length(), 4000))).orElse(""))
        );
    }

    @Override
    public void finish(boolean success, long jobExecutionId) {
        client.finish(new JobExecutionFinishRequest().jobExecutionId(jobExecutionId).success(success));
    }

    @Override
    public JobExecution getJobExecution(long jobExecutionId) {
        return mapper.map(
            client.getJobExecution(jobExecutionId)
        );
    }

    @Override
    public List<JobExecution> getRunningJobExecutions(String jobName, LocalDateTime since) {
        Objects.requireNonNull(jobName, "jobName is required");
        Objects.requireNonNull(since, "since is required");

        var searchCriteria = new JobExecutionSearchCriteria()
            .jobName(jobName)
            .createdAt(new DateTimeRange().start(since))
            .finished(false);
        return mapper.map(
            client.getJobExecutions(0, Integer.MAX_VALUE, searchCriteria).getJobExecutions()
        );
    }

    @Override
    public JobExecution getLastSuccessfulJobExecution(String jobName) {
        var searchCriteria = new JobExecutionSearchCriteria()
            .jobName(jobName)
            .success(true)
            .sortAttribute("createdAt")
            .sortDirection("desc");
        return client.getJobExecutions(0, 1, searchCriteria).getJobExecutions().stream()
            .findFirst()
            .map(mapper::map)
            .orElse(null);
    }

    @Override
    protected String getJobName(long jobExecutionId) {
        return client.getJobName(jobExecutionId);
    }

}
