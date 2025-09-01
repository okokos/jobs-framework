package nl.ivho.library.jobs.model;

import lombok.Setter;
import nl.ivho.library.jobs.core.ConcurrencyPolicy;
import nl.ivho.library.jobs.core.Task;
import nl.ivho.library.jobs.exception.TaskException;
import nl.ivho.library.jobs.service.InternalJobExecutionService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static java.util.Optional.ofNullable;

public final class JobImpl extends AbstractJob {

    private final List<Task> tasks = new ArrayList<>();

    @Setter
    private Task onStart;
    @Setter
    private Task onSuccess;
    @Setter
    private Task onError;

    @Setter
    private ConcurrencyPolicy concurrencyPolicy = ConcurrencyPolicy.DEFAULT;

    public JobImpl(String name) {
        super(name);
    }

    @Override
    protected void execute(JobContext context) {
        Objects.requireNonNull(context, "context is required");
        if (context.jobExecutionId() != null) {
            throw new IllegalStateException("JobContext already contains a jobExecutionId");
        }

        InternalJobExecutionService service = getJobExecutionService();
        long jobExecutionId = service.create(getName());
        service.log(jobExecutionId, "Job aangemaakt");
        context.jobExecutionId(jobExecutionId);

        boolean success = true;
        try {
            validateConcurrencyPolicy(context);
            executeTask(this.onStart, context);
            this.tasks.forEach(task -> executeTask(task, context));
        } catch (Exception e) {
            success = false;
            context.setException(e);
            service.log(jobExecutionId, e.getMessage(), e);
        } finally {
            service.finish(success, jobExecutionId);
            service.log(jobExecutionId, "Job gereed");
            if (success) {
                executeTask(this.onSuccess, context);
            } else {
                executeTask(this.onError, context);
            }
        }
    }

    private void validateConcurrencyPolicy(JobContext context) {
        if (context.ignoreConcurrencyPolicy() || concurrencyPolicy == null || concurrencyPolicy.maxConcurrentJobs() == 0) {
            return;
        }

        // kijk hoeveel job executions bezig zijn binnen de validatieperiode
        var since = ofNullable(concurrencyPolicy.validationPeriod())
            .map(period -> LocalDateTime.now().minus(period))
            .orElse(LocalDateTime.MIN);
        var runningJobs = getJobExecutionService().getRunningJobExecutions(getName(), since).size();
        if (runningJobs > concurrencyPolicy.maxConcurrentJobs()) {
            throw new IllegalStateException("ConcurrencyPolicy violation of job %s: %s running job executions (max %s) since %s".formatted(
                getName(), runningJobs, concurrencyPolicy.maxConcurrentJobs(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").format(since)));
        }
    }

    private void executeTask(Task task, JobContext context) {
        try {
            if (task != null) {
                task.execute(context);
            }
        } catch (Exception e) {
            throw new TaskException("Error executing task", e);
        }
    }

    public void setTasks(List<Task> tasks) {
        this.tasks.clear();
        this.tasks.addAll(tasks);
    }

}
