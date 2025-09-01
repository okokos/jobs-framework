package nl.ivho.library.jobs.core;

import nl.ivho.library.jobs.model.JobImpl;

import java.util.ArrayList;
import java.util.List;

public class JobBuilder {

    private final String name;

    private final List<Task> tasks = new ArrayList<>();
    private Task onStart;
    private Task onSuccess;
    private Task onError;

    private ConcurrencyPolicy concurrencyPolicy = ConcurrencyPolicy.DEFAULT;

    public JobBuilder() {
        this(null);
    }

    public JobBuilder(String name) {
        this.name = name;
    }

    public JobBuilder onStart(Task task) {
        this.onStart = task;
        return this;
    }

    public JobBuilder onSuccess(Task task) {
        this.onSuccess = task;
        return this;
    }

    public JobBuilder onError(Task task) {
        this.onError = task;
        return this;
    }

    public JobBuilder addTask(Task task) {
        this.tasks.add(task);
        return this;
    }

    public JobBuilder concurrencyPolicy(ConcurrencyPolicy concurrencyPolicy) {
        this.concurrencyPolicy = concurrencyPolicy;
        return this;
    }

    public Job build() {
        JobImpl job = new JobImpl(name);
        job.setTasks(tasks);
        job.setOnStart(onStart);
        job.setOnSuccess(onSuccess);
        job.setOnError(onError);
        job.setConcurrencyPolicy(concurrencyPolicy);
        return job;
    }

}
