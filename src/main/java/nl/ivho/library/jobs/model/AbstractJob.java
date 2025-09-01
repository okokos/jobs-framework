package nl.ivho.library.jobs.model;

import nl.ivho.library.jobs.core.Job;
import nl.ivho.library.jobs.service.InternalJobExecutionService;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.BeanNameAware;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.lang.NonNull;

import java.util.Objects;

public abstract class AbstractJob implements Job, BeanNameAware, InitializingBean, ApplicationContextAware {

    private String name;
    private InternalJobExecutionService jobExecutionService;

    protected AbstractJob(String name) {
        this.name = name;
    }

    @Override
    public void setBeanName(@NonNull String name) {
        if (this.name == null) {
            this.name = name;
        }
    }

    @Override
    public void afterPropertiesSet() {
        if (name == null) {
            throw new IllegalArgumentException("name is required");
        }
        if (jobExecutionService == null) {
            throw new IllegalArgumentException("jobExecutionService is required");
        }
    }

    @Override
    public void setApplicationContext(@NonNull ApplicationContext applicationContext) throws BeansException {
        if (jobExecutionService == null) {
            jobExecutionService = applicationContext.getBean(InternalJobExecutionService.class);
        }
    }

    @Override
    public final String getName() {
        return name;
    }

    final InternalJobExecutionService getJobExecutionService() {
        return jobExecutionService;
    }

    @Override
    public void run() {
        run(new JobContext());
    }

    @Override
    public void run(JobContext context) {
        Objects.requireNonNull(context, "context is required");
        execute(context);
    }

    protected abstract void execute(JobContext context);

}
