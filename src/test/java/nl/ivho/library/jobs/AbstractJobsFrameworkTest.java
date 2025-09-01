package nl.ivho.library.jobs;

import nl.ivho.library.jobs.core.Job;
import nl.ivho.library.jobs.core.Task;
import nl.ivho.library.jobs.test.JobsTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.SpyBean;

@JobsTest
abstract class AbstractJobsFrameworkTest {

    @Autowired
    Job basicJob;
    @Autowired
    Job callbacksJob;
    @Autowired
    Job oneConcurrencyJob;
    @Autowired
    Job onePer24HoursConcurrencyJob;
    @Autowired
    Job unlimitedConcurrencyJob;
    @Autowired
    Job customConcurrencyJob;

    @SpyBean(name = "task1")
    Task task1;
    @SpyBean(name = "task2")
    Task task2;
    @SpyBean(name = "startTask")
    Task startTask;
    @SpyBean(name = "successTask")
    Task successTask;
    @SpyBean(name = "errorTask")
    Task errorTask;

    @Test
    abstract void basic();

    @Test
    abstract void callbacks();

    @Test
    abstract void error();

    @Test
    abstract void jobsStillRunning();

    @Test
    abstract void oneConcurrency();

    @Test
    abstract void onePer24HoursConcurrency();

    @Test
    abstract void unlimitedConcurrency();

    @Test
    abstract void customConcurrency();

    @Test
    abstract void getLastSuccessfulJobExecution();

    @Test
    abstract void context();

    @Test
    abstract void ignoreConcurrencyPolicy();

}
