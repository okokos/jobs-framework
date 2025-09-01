package nl.ivho.library.jobs;

import nl.ivho.library.jobs.core.Job;
import nl.ivho.library.jobs.model.JobContext;
import nl.ivho.library.jobs.model.JobExecution;
import nl.ivho.library.jobs.service.InternalJobExecutionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@TestPropertySource(properties = "jobs.service.enabled=false")
class LocalJobsFrameworkTest extends AbstractJobsFrameworkTest {

    @Autowired
    InternalJobExecutionService service;

    @BeforeEach
    void setUp() {
        resetJobExecutions();
    }

    @Override
    @Test
    void basic() {
        basicJob.run();

        assertEquals("basicJob", basicJob.getName());

        List<JobExecution> jobExecutions = getJobExecutions();
        assertEquals(1, jobExecutions.size());
        assertEquals("basicJob", jobExecutions.getFirst().getJobName());
        assertEquals(2, jobExecutions.getFirst().getMessages().size());
        assertTrue(jobExecutions.getFirst().getSuccess());

        InOrder inOrder = inOrder(task1, task2, startTask, successTask, errorTask);
        inOrder.verify(task1).execute(any());
        inOrder.verify(task2).execute(any());
        verifyNoMoreInteractions(task1, task2, startTask, successTask, errorTask);
    }

    @Override
    @Test
    void callbacks() {
        callbacksJob.run();

        assertEquals("jobWithCallbacks", callbacksJob.getName());

        List<JobExecution> jobExecutions = getJobExecutions();
        assertEquals(1, jobExecutions.size());
        assertEquals("jobWithCallbacks", jobExecutions.getFirst().getJobName());
        assertEquals(2, jobExecutions.getFirst().getMessages().size());
        assertTrue(jobExecutions.getFirst().getSuccess());

        InOrder inOrder = inOrder(task1, task2, startTask, successTask, errorTask);
        inOrder.verify(startTask).execute(any());
        inOrder.verify(task1).execute(any());
        inOrder.verify(task2).execute(any());
        inOrder.verify(successTask).execute(any());
        verifyNoMoreInteractions(task1, task2, startTask, successTask, errorTask);
    }

    @Override
    @Test
    void error() {
        doThrow(new RuntimeException("Exception test")).when(task1).execute(any());

        callbacksJob.run();

        assertEquals("jobWithCallbacks", callbacksJob.getName());

        List<JobExecution> jobExecutions = getJobExecutions();
        assertEquals(1, jobExecutions.size());
        assertEquals("jobWithCallbacks", jobExecutions.getFirst().getJobName());
        assertEquals(3, jobExecutions.getFirst().getMessages().size());
        assertFalse(jobExecutions.getFirst().getSuccess());

        InOrder inOrder = inOrder(task1, task2, startTask, successTask, errorTask);
        inOrder.verify(startTask).execute(any());
        inOrder.verify(task1).execute(any());
        inOrder.verify(errorTask).execute(any());
        verifyNoMoreInteractions(task1, task2, startTask, successTask, errorTask);
    }

    @Override
    @Test
    void jobsStillRunning() {
        service.create("basicJob");

        basicJob.run();

        List<JobExecution> jobExecutions = getJobExecutions();
        jobExecutions.sort(Comparator.comparing(JobExecution::getId));
        assertEquals(2, jobExecutions.size());
        jobExecutions.forEach(e -> assertEquals("basicJob", e.getJobName()));
        assertNull(jobExecutions.getFirst().getSuccess());
        assertFalse(jobExecutions.getLast().getSuccess());
    }

    @Override
    @Test
    void oneConcurrency() {
        Job job = oneConcurrencyJob;

        service.create(job.getName());

        job.run();

        List<JobExecution> jobExecutions = getJobExecutions();
        jobExecutions.sort(Comparator.comparing(JobExecution::getId));
        assertEquals(2, jobExecutions.size());
        jobExecutions.forEach(e -> assertEquals(job.getName(), e.getJobName()));
        assertNull(jobExecutions.getFirst().getSuccess());
        assertFalse(jobExecutions.getLast().getSuccess());
    }

    @Override
    @Test
    void onePer24HoursConcurrency() {
        Job job = onePer24HoursConcurrencyJob;

        service.getJobExecution(service.create(job.getName())).setCreatedAt(LocalDateTime.now().minusHours(23));

        job.run();

        List<JobExecution> jobExecutions = getJobExecutions();
        jobExecutions.sort(Comparator.comparing(JobExecution::getId));
        assertEquals(2, jobExecutions.size());
        jobExecutions.forEach(e -> assertEquals(job.getName(), e.getJobName()));
        assertNull(jobExecutions.getFirst().getSuccess());
        assertFalse(jobExecutions.getLast().getSuccess());
    }

    @Override
    @Test
    void unlimitedConcurrency() {
        Job job = unlimitedConcurrencyJob;

        service.create(job.getName());
        service.create(job.getName());

        job.run();

        List<JobExecution> jobExecutions = getJobExecutions();
        jobExecutions.sort(Comparator.comparing(JobExecution::getId));
        assertEquals(3, jobExecutions.size());
        jobExecutions.forEach(e -> assertEquals(job.getName(), e.getJobName()));
        assertNull(jobExecutions.getFirst().getSuccess());
        assertNull(jobExecutions.get(1).getSuccess());
        assertTrue(jobExecutions.getLast().getSuccess());
    }

    @Override
    @Test
    void customConcurrency() {
        Job job = customConcurrencyJob;

        service.create(job.getName());
        service.getJobExecution(service.create(job.getName())).setCreatedAt(LocalDateTime.now().minusDays(3));

        job.run();

        List<JobExecution> jobExecutions = getJobExecutions();
        jobExecutions.sort(Comparator.comparing(JobExecution::getId));
        assertEquals(3, jobExecutions.size());
        jobExecutions.forEach(e -> assertEquals(job.getName(), e.getJobName()));
        assertNull(jobExecutions.getFirst().getSuccess());
        assertNull(jobExecutions.get(1).getSuccess());
        assertTrue(jobExecutions.getLast().getSuccess());
    }

    @Override
    @Test
    void getLastSuccessfulJobExecution() {
        var now = LocalDateTime.now();

        // successful job started 10 hours ago
        var id = service.getJobExecution(service.create("basicJob")).setCreatedAt(now.minusHours(10)).getId();
        service.finish(true, id);

        // successful job started 9 hours ago (this is the expected result)
        long expected = service.getJobExecution(service.create("basicJob")).setCreatedAt(now.minusHours(9)).getId();
        service.finish(true, expected);

        // failed job started 8 hours ago
        id = service.getJobExecution(service.create("basicJob")).setCreatedAt(now.minusHours(8)).getId();
        service.finish(false, id);

        // running job started 7 hours ago
        service.getJobExecution(service.create("basicJob")).setCreatedAt(now.minusHours(7));

        var result = service.getLastSuccessfulJobExecution("basicJob");

        assertNotNull(result);
        assertEquals("basicJob", result.getJobName());
        assertTrue(result.getSuccess());
        assertEquals(expected, result.getId());
    }

    @Override
    @Test
    void context() {
        ArgumentCaptor<JobContext> contextCaptor = ArgumentCaptor.forClass(JobContext.class);
        doCallRealMethod().when(startTask).execute(contextCaptor.capture());

        callbacksJob.run(new JobContext().setAttribute("start-param", "provided"));

        JobContext context = contextCaptor.getValue();

        List<String> attributes = List.of(context.getAttributeNames());
        assertEquals(5, attributes.size());
        attributes.stream().filter(name -> !name.equals("start-param"))
            .forEach(name -> assertEquals("executed", context.getAttribute(name)));
        assertEquals("provided", context.getAttribute("start-param"));
        assertFalse(context.hasAttribute("errorTask"));
    }

    @Override
    @Test
    void ignoreConcurrencyPolicy() {
        Job job = oneConcurrencyJob;

        service.create(job.getName());

        job.run(new JobContext().ignoreConcurrencyPolicy(true));

        List<JobExecution> jobExecutions = getJobExecutions();
        jobExecutions.sort(Comparator.comparing(JobExecution::getCreatedAt));
        assertEquals(2, jobExecutions.size());
        jobExecutions.forEach(e -> assertEquals(job.getName(), e.getJobName()));
        assertNull(jobExecutions.getFirst().getSuccess());
        assertTrue(jobExecutions.getLast().getSuccess());
    }

    @SuppressWarnings("unchecked")
    private List<JobExecution> getJobExecutions() {
        Map<Long, JobExecution> jobExecutions = (Map<Long, JobExecution>) ReflectionTestUtils.getField(service, "jobExecutions");
        assertNotNull(jobExecutions);
        return new ArrayList<>(jobExecutions.values());
    }

    @SuppressWarnings("unchecked")
    private void resetJobExecutions() {
        Map<Long, JobExecution> jobExecutions = (Map<Long, JobExecution>) ReflectionTestUtils.getField(service, "jobExecutions");
        assertNotNull(jobExecutions);
        jobExecutions.clear();
    }

}
