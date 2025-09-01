package nl.ivho.library.jobs.service;

import nl.ivho.library.jobs.model.JobExecution;
import nl.ivho.library.jobs.model.JobExecutionMessage;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

import static java.util.Optional.ofNullable;

public class LocalJobExecutionService extends MessagingJobExecutionService {

    private final Map<Long, JobExecution> jobExecutions = new HashMap<>();

    private long id = 0;

    @Override
    public long create(String name) {
        JobExecution jobExecution = JobExecution.builder().id(id++).jobName(name).createdAt(LocalDateTime.now()).build();
        jobExecutions.put(jobExecution.getId(), jobExecution);
        return jobExecution.getId();
    }

    @Override
    protected void message(long jobExecutionId, String message) {
        JobExecution jobExecution = getJobExecution(jobExecutionId);
        JobExecutionMessage jobExecutionMessage = JobExecutionMessage.builder().id(id++).createdAt(LocalDateTime.now()).message(message).build();
        jobExecutions.put(jobExecutionId, jobExecution.addMessage(jobExecutionMessage));
    }

    @Override
    public void finish(boolean success, long jobExecutionId) {
        var end = LocalDateTime.now();
        JobExecution jobExecution = getJobExecution(jobExecutionId);
        jobExecution.setFinishedAt(end)
            .setDuration(Duration.between(jobExecution.getCreatedAt(), end).toMillis())
            .setSuccess(success);
        jobExecutions.put(jobExecutionId, jobExecution);
    }

    @Override
    public JobExecution getJobExecution(long jobExecutionId) {
        return ofNullable(jobExecutions.get(jobExecutionId))
            .orElseThrow(() -> new IllegalArgumentException("JobExecution not found: " + jobExecutionId));
    }

    @Override
    public List<JobExecution> getRunningJobExecutions(String jobName, LocalDateTime since) {
        Objects.requireNonNull(jobName, "jobName is required");
        Objects.requireNonNull(since, "since is required");

        return jobExecutions.values().stream()
            .filter(e -> e.getJobName().equals(jobName))
            .filter(e -> e.getFinishedAt() == null)
            .filter(e -> e.getCreatedAt().isAfter(since))
            .toList();
    }

    @Override
    public JobExecution getLastSuccessfulJobExecution(String jobName) {
        return jobExecutions.values().stream()
            .filter(e -> e.getJobName().equals(jobName))
            .filter(e -> e.getSuccess() != null && e.getSuccess())
            .max(Comparator.comparing(JobExecution::getCreatedAt))
            .orElse(null);
    }

    @Override
    protected String getJobName(long jobExecutionId) {
        return getJobExecution(jobExecutionId).getJobName();
    }

}
