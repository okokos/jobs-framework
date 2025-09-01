package nl.ivho.library.jobs.test;

import nl.ivho.library.jobs.core.ConcurrencyPolicy;
import nl.ivho.library.jobs.core.Job;
import nl.ivho.library.jobs.core.JobBuilder;
import nl.ivho.library.jobs.core.Task;
import nl.ivho.library.jobs.model.JobContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Period;

import static org.junit.jupiter.api.Assertions.assertFalse;

@Configuration
public class TestConfiguration {

    @Bean
    Job basicJob() {
        return new JobBuilder()
            .addTask(task1())
            .addTask(task2())
            .build();
    }

    @Bean
    Job callbacksJob() {
        return new JobBuilder("jobWithCallbacks")
            .addTask(task1())
            .addTask(task2())
            .onStart(startTask())
            .onSuccess(successTask())
            .onError(errorTask())
            .build();
    }

    @Bean
    Job oneConcurrencyJob() {
        return new JobBuilder()
            .concurrencyPolicy(ConcurrencyPolicy.ONE)
            .build();
    }

    @Bean
    Job onePer24HoursConcurrencyJob() {
        return new JobBuilder()
            .concurrencyPolicy(ConcurrencyPolicy.ONE_PER_24_HOURS)
            .build();
    }

    @Bean
    Job unlimitedConcurrencyJob() {
        return new JobBuilder()
            .concurrencyPolicy(ConcurrencyPolicy.UNLIMITED)
            .build();
    }

    @Bean
    Job customConcurrencyJob() {
        return new JobBuilder()
            .concurrencyPolicy(ConcurrencyPolicy.of(2, Period.ofDays(2)))
            .build();
    }

    @Bean
    Task task1() {
        return new TestTask("task1");
    }

    @Bean
    Task task2() {
        return new TestTask("task2");
    }

    @Bean
    Task startTask() {
        return new TestTask("startTask");
    }

    @Bean
    Task successTask() {
        return new TestTask("successTask");
    }

    @Bean
    Task errorTask() {
        return new TestTask("errorTask");
    }

    record TestTask(String name) implements Task {
        @Override
        public void execute(JobContext context) {
            context.setAttribute(name, "test");
            if (context.hasAttribute(name)) {
                // test set attribute with null value and remove attribute
                context
                    .setAttribute("attr", "value")
                    .removeAttribute("attr")
                    .setAttribute(name, null);
                assertFalse(context.hasAttribute("attr"));
                assertFalse(context.hasAttribute(name));
            }
            context.setAttribute(name, "executed");
        }
    }

}
