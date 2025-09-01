package nl.ivho.library.jobs.core;

import nl.ivho.library.jobs.model.JobContext;

public interface Job {

    String getName();

    void run();

    void run(JobContext context);

}
