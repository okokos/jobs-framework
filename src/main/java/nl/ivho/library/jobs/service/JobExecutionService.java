package nl.ivho.library.jobs.service;

import nl.ivho.library.jobs.model.JobExecution;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Publieke service voor het werken met {@link JobExecution}s.
 */
public interface JobExecutionService {

    /**
     * Voeg een log bericht toe aan een job execution.
     *
     * @param jobExecutionId de id van de job execution
     * @param message        het bericht
     * @param arguments      optionele argumenten voor het bericht
     */
    void log(long jobExecutionId, String message, Object... arguments);

    /**
     * Haal een job execution op.
     *
     * @param jobExecutionId de id van de job execution
     * @return de job execution
     */
    JobExecution getJobExecution(long jobExecutionId);

    /**
     * Haal de laatste succesvolle job execution op van een job.
     *
     * @param jobName de naam van de job
     * @return de job execution of null als er geen succesvolle job execution is
     */
    JobExecution getLastSuccessfulJobExecution(String jobName);

    /**
     * Haal alle lopende job executions op die aangemaakt zijn sinds een bepaalde tijd.
     */
    List<JobExecution> getRunningJobExecutions(String jobName, LocalDateTime since);

}
