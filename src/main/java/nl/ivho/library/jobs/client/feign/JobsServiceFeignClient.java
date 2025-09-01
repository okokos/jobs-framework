package nl.ivho.library.jobs.client.feign;

import nl.ivho.services.jobs.api.gen.model.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "jobs-service", url = "${jobs.service.url}", path = "/v1/job-executions",
    configuration = JobsServiceClientConfiguration.class)
public interface JobsServiceFeignClient {

    @GetMapping
    ResponseEntity<JobExecutionPage> getJobExecutions(@RequestParam("pageNumber") Integer pageNumber,
                                                      @RequestParam("pageSize") Integer pageSize,
                                                      @RequestBody JobExecutionSearchCriteria searchCriteria);

    @GetMapping("/{id}")
    ResponseEntity<JobExecution> getJobExecution(@PathVariable("id") Long id);

    @PostMapping("/create")
    ResponseEntity<Long> create(JobExecutionCreateRequest request);

    @PostMapping("/finish")
    ResponseEntity<Void> finish(JobExecutionFinishRequest request);

    @PostMapping("/message")
    ResponseEntity<Void> message(JobExecutionMessageRequest request);

    @GetMapping("/{id}/job-name")
    ResponseEntity<String> getJobName(@PathVariable("id") Long jobExecutionId);

}
