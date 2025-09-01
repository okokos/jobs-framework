package nl.ivho.library.jobs.mapper;

import nl.ivho.library.jobs.mapper.configuration.MapperConfiguration;
import nl.ivho.library.jobs.model.JobExecution;
import nl.ivho.library.jobs.model.JobExecutionMessage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(config = MapperConfiguration.class)
public interface JobExecutionMapper {

    JobExecution map(nl.ivho.services.jobs.api.gen.model.JobExecution jobExecution);

    @Mapping(target = "jobExecution", ignore = true)
    JobExecutionMessage map(nl.ivho.services.jobs.api.gen.model.JobExecutionMessage jobExecutionMessage);

    List<JobExecution> map(List<nl.ivho.services.jobs.api.gen.model.JobExecution> jobExecutionList);

}
