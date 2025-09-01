package nl.ivho.library.jobs.service;

import nl.ivho.library.jobs.model.JobExecution;

/**
 * Interne service voor het werken met {@link JobExecution}s.
 * Deze service is bedoeld voor gebruik binnen de library en is niet bedoeld voor externe gebruikers.
 */
public interface InternalJobExecutionService extends JobExecutionService {

    /**
     * Maak een nieuwe job execution aan.
     *
     * @param name de naam van de job
     * @return de id van de nieuwe job execution
     */
    long create(String name);

    /**
     * Markeer een job execution als gereed.
     *
     * @param success        of de job succesvol was
     * @param jobExecutionId de id van de job execution
     */
    void finish(boolean success, long jobExecutionId);

}
