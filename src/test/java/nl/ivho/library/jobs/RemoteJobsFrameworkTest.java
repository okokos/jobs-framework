package nl.ivho.library.jobs;

import nl.ivho.library.jobs.client.feign.JobsServiceFeignClient;
import nl.ivho.library.jobs.core.Job;
import nl.ivho.library.jobs.model.JobContext;
import nl.ivho.library.jobs.service.JobExecutionService;
import nl.ivho.services.jobs.api.gen.model.JobExecution;
import nl.ivho.services.jobs.api.gen.model.JobExecutionFinishRequest;
import nl.ivho.services.jobs.api.gen.model.JobExecutionPage;
import nl.ivho.services.jobs.api.gen.model.JobExecutionSearchCriteria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.ResponseEntity;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RemoteJobsFrameworkTest extends AbstractJobsFrameworkTest {

    @Autowired
    JobExecutionService service;
    @MockBean
    JobsServiceFeignClient jobsServiceFeignClient;

    @BeforeEach
    void setUp() {
        when(jobsServiceFeignClient.create(any())).thenReturn(ResponseEntity.ok(1L));
        when(jobsServiceFeignClient.getJobExecutions(eq(0), eq(Integer.MAX_VALUE), any()))
            .thenReturn(ResponseEntity.ok(new JobExecutionPage().jobExecutions(List.of())));
        when(jobsServiceFeignClient.message(any())).thenReturn(ResponseEntity.noContent().build());
        when(jobsServiceFeignClient.finish(any())).thenReturn(ResponseEntity.noContent().build());
    }

    @Override
    @Test
    void basic() {
        when(jobsServiceFeignClient.getJobName(anyLong())).thenReturn(ResponseEntity.ok(basicJob.getName()));

        basicJob.run();

        assertEquals("basicJob", basicJob.getName());

        InOrder inOrder = inOrder(task1, task2, startTask, successTask, errorTask);
        inOrder.verify(task1).execute(any());
        inOrder.verify(task2).execute(any());
        verifyNoMoreInteractions(task1, task2, startTask, successTask, errorTask);
    }

    @Override
    @Test
    void callbacks() {
        when(jobsServiceFeignClient.getJobName(anyLong())).thenReturn(ResponseEntity.ok(callbacksJob.getName()));

        callbacksJob.run();

        assertEquals("jobWithCallbacks", callbacksJob.getName());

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
        var captor = ArgumentCaptor.forClass(JobContext.class);
        doThrow(new RuntimeException("Exception test")).when(task1).execute(captor.capture());
        when(jobsServiceFeignClient.getJobName(anyLong())).thenReturn(ResponseEntity.ok(callbacksJob.getName()));

        callbacksJob.run();

        assertEquals("jobWithCallbacks", callbacksJob.getName());

        InOrder inOrder = inOrder(task1, task2, startTask, successTask, errorTask);
        inOrder.verify(startTask).execute(any());
        inOrder.verify(task1).execute(any());
        inOrder.verify(errorTask).execute(any());
        verifyNoMoreInteractions(task1, task2, startTask, successTask, errorTask);

        assertNotNull(captor.getValue().getException());
        assertEquals("Exception test", captor.getValue().getException().getCause().getMessage());
    }

    @Override
    @Test
    void jobsStillRunning() {
        when(jobsServiceFeignClient.getJobExecutions(eq(0), eq(Integer.MAX_VALUE), any()))
            .thenReturn(ResponseEntity.ok(new JobExecutionPage().jobExecutions(List.of(
                new JobExecution().jobName("basicJob").id(1L),
                new JobExecution().jobName("basicJob").id(2L)
            ))));
        var finishRequestCaptor = ArgumentCaptor.forClass(JobExecutionFinishRequest.class);
        when(jobsServiceFeignClient.finish(finishRequestCaptor.capture())).thenReturn(ResponseEntity.noContent().build());
        when(jobsServiceFeignClient.getJobName(anyLong())).thenReturn(ResponseEntity.ok(basicJob.getName()));

        basicJob.run();

        assertEquals(1, finishRequestCaptor.getValue().getJobExecutionId());
        assertFalse(finishRequestCaptor.getValue().isSuccess());
    }

    @Override
    @Test
    void oneConcurrency() {
        Job job = oneConcurrencyJob;

        var criteriaCaptor = ArgumentCaptor.forClass(JobExecutionSearchCriteria.class);
        when(jobsServiceFeignClient.getJobExecutions(eq(0), eq(Integer.MAX_VALUE), criteriaCaptor.capture()))
            .thenReturn(ResponseEntity.ok(new JobExecutionPage().jobExecutions(List.of(
                new JobExecution().jobName(job.getName()).id(1L),
                new JobExecution().jobName(job.getName()).id(2L)
            ))));
        var finishRequestCaptor = ArgumentCaptor.forClass(JobExecutionFinishRequest.class);
        when(jobsServiceFeignClient.finish(finishRequestCaptor.capture())).thenReturn(ResponseEntity.noContent().build());
        when(jobsServiceFeignClient.getJobName(anyLong())).thenReturn(ResponseEntity.ok(job.getName()));

        job.run();

        var criteria = criteriaCaptor.getValue();
        assertEquals(job.getName(), criteria.getJobName());
        assertFalse(criteria.isFinished());
        assertThat(criteria.getCreatedAt().getStart())
            .isCloseTo(LocalDateTime.MIN, within(10, ChronoUnit.SECONDS));
        assertEquals(1, finishRequestCaptor.getValue().getJobExecutionId());
        assertFalse(finishRequestCaptor.getValue().isSuccess());
    }

    @Override
    @Test
    void onePer24HoursConcurrency() {
        Job job = onePer24HoursConcurrencyJob;

        var criteriaCaptor = ArgumentCaptor.forClass(JobExecutionSearchCriteria.class);
        when(jobsServiceFeignClient.getJobExecutions(eq(0), eq(Integer.MAX_VALUE), criteriaCaptor.capture()))
            .thenReturn(ResponseEntity.ok(new JobExecutionPage().jobExecutions(List.of(
                new JobExecution().jobName(job.getName()).id(1L),
                new JobExecution().jobName(job.getName()).id(2L)
            ))));
        var finishRequestCaptor = ArgumentCaptor.forClass(JobExecutionFinishRequest.class);
        when(jobsServiceFeignClient.finish(finishRequestCaptor.capture())).thenReturn(ResponseEntity.noContent().build());
        when(jobsServiceFeignClient.getJobName(anyLong())).thenReturn(ResponseEntity.ok(job.getName()));

        job.run();

        var criteria = criteriaCaptor.getValue();
        assertEquals(job.getName(), criteria.getJobName());
        assertFalse(criteria.isFinished());
        assertThat(criteria.getCreatedAt().getStart())
            .isCloseTo(LocalDateTime.now().minus(Duration.ofHours(24)), within(10, ChronoUnit.SECONDS));
        assertEquals(1, finishRequestCaptor.getValue().getJobExecutionId());
        assertFalse(finishRequestCaptor.getValue().isSuccess());
    }

    @Override
    @Test
    void unlimitedConcurrency() {
        Job job = unlimitedConcurrencyJob;

        var finishRequestCaptor = ArgumentCaptor.forClass(JobExecutionFinishRequest.class);
        when(jobsServiceFeignClient.finish(finishRequestCaptor.capture())).thenReturn(ResponseEntity.noContent().build());
        when(jobsServiceFeignClient.getJobName(anyLong())).thenReturn(ResponseEntity.ok(job.getName()));

        job.run();

        assertEquals(1, finishRequestCaptor.getValue().getJobExecutionId());
        assertTrue(finishRequestCaptor.getValue().isSuccess());
    }

    @Override
    @Test
    void customConcurrency() {
        Job job = customConcurrencyJob;

        var criteriaCaptor = ArgumentCaptor.forClass(JobExecutionSearchCriteria.class);
        when(jobsServiceFeignClient.getJobExecutions(eq(0), eq(Integer.MAX_VALUE), criteriaCaptor.capture()))
            .thenReturn(ResponseEntity.ok(new JobExecutionPage().jobExecutions(List.of(
                new JobExecution().jobName(job.getName()).id(1L),
                new JobExecution().jobName(job.getName()).id(2L),
                new JobExecution().jobName(job.getName()).id(3L)
            ))));
        var finishRequestCaptor = ArgumentCaptor.forClass(JobExecutionFinishRequest.class);
        when(jobsServiceFeignClient.finish(finishRequestCaptor.capture())).thenReturn(ResponseEntity.noContent().build());
        when(jobsServiceFeignClient.getJobName(anyLong())).thenReturn(ResponseEntity.ok(job.getName()));

        job.run();

        var criteria = criteriaCaptor.getValue();
        assertEquals(job.getName(), criteria.getJobName());
        assertFalse(criteria.isFinished());
        assertThat(criteria.getCreatedAt().getStart())
            .isCloseTo(LocalDateTime.now().minus(Period.ofDays(2)), within(10, ChronoUnit.SECONDS));
        assertEquals(1, finishRequestCaptor.getValue().getJobExecutionId());
        assertFalse(finishRequestCaptor.getValue().isSuccess());
    }

    @Override
    @Test
    void getLastSuccessfulJobExecution() {
        var captor = ArgumentCaptor.forClass(JobExecutionSearchCriteria.class);
        when(jobsServiceFeignClient.getJobExecutions(eq(0), eq(1), captor.capture()))
            .thenReturn(ResponseEntity.ok(new JobExecutionPage().jobExecutions(List.of(
                new JobExecution().jobName("basicJob").success(true).createdAt(LocalDateTime.now()).id(1L)
            ))));
        when(jobsServiceFeignClient.getJobName(anyLong())).thenReturn(ResponseEntity.ok("basicJob"));

        var result = service.getLastSuccessfulJobExecution("basicJob");

        assertNotNull(result);
        assertEquals("basicJob", captor.getValue().getJobName());
        assertTrue(captor.getValue().isSuccess());
        assertEquals("createdAt", captor.getValue().getSortAttribute());
        assertEquals("desc", captor.getValue().getSortDirection());
    }

    @Override
    @Test
    void context() {
        ArgumentCaptor<JobContext> contextCaptor = ArgumentCaptor.forClass(JobContext.class);
        doCallRealMethod().when(startTask).execute(contextCaptor.capture());
        when(jobsServiceFeignClient.getJobName(anyLong())).thenReturn(ResponseEntity.ok(callbacksJob.getName()));

        callbacksJob.run();

        JobContext context = contextCaptor.getValue();

        List<String> attributes = List.of(context.getAttributeNames());
        assertEquals(4, attributes.size());
        attributes.forEach(name -> assertEquals("executed", context.getAttribute(name)));
        assertFalse(context.hasAttribute("errorTask"));
    }

    @Override
    @Test
    void ignoreConcurrencyPolicy() {
        Job job = oneConcurrencyJob;

        var finishRequestCaptor = ArgumentCaptor.forClass(JobExecutionFinishRequest.class);
        when(jobsServiceFeignClient.finish(finishRequestCaptor.capture())).thenReturn(ResponseEntity.noContent().build());
        when(jobsServiceFeignClient.getJobName(anyLong())).thenReturn(ResponseEntity.ok(job.getName()));

        job.run(new JobContext().ignoreConcurrencyPolicy(true));

        assertEquals(1, finishRequestCaptor.getValue().getJobExecutionId());
        assertTrue(finishRequestCaptor.getValue().isSuccess());
    }

}
