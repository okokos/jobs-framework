package nl.ivho.library.jobs.core;

import nl.ivho.library.jobs.model.JobContext;

@FunctionalInterface
public interface Task {

    void execute(JobContext context);

}
