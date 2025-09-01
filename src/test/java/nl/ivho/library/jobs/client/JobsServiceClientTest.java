package nl.ivho.library.jobs.client;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.github.tomakehurst.wiremock.client.WireMock;
import nl.ivho.library.jobs.client.feign.JobsServiceFeignClient;
import nl.ivho.library.jobs.exception.ServiceAuthenticationException;
import nl.ivho.library.jobs.test.JobsTest;
import nl.ivho.services.jobs.api.gen.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpHeaders;
import org.springframework.test.annotation.DirtiesContext;
import org.wiremock.spring.EnableWireMock;

import java.time.Instant;
import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

@JobsTest
@EnableWireMock
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)

class JobsServiceClientTest {

    @Autowired
    JobsServiceClient client;

    @MockBean
    JobsServiceFeignClient jobsServiceFeignClient;

    @BeforeEach
    void setUp() {
        //WireMock.stubFor(post("/jobs-service/v1/auth").willReturn(ok().withHeader(HttpHeaders.AUTHORIZATION, jwt())));
    }

    // TODO @Test
    void getJobExecutions() {
        var page = new JobExecutionPage().number(0).numberOfElements(2).jobExecutions(List.of(new JobExecution(), new JobExecution()));
        WireMock.stubFor(get("/jobs-service/v1/job-executions?pageNumber=0&pageSize=10").willReturn(jsonResponse(page, 200)));

        var result = client.getJobExecutions(0, 10, new JobExecutionSearchCriteria().jobName("testJob"));

        assertEquals(0, result.getNumber());
        assertEquals(2, result.getNumberOfElements());
        assertEquals(2, result.getJobExecutions().size());
    }

    // TODO @Test
    void getJobExecution() {
        var jobExecution = new JobExecution().jobName("testJob").id(1L);
        WireMock.stubFor(get("/jobs-service/v1/job-executions/" + jobExecution.getId()).willReturn(jsonResponse(jobExecution, 200)));

        var result = client.getJobExecution(1);

        assertEquals(jobExecution.getId(), result.getId());
        assertEquals(jobExecution.getJobName(), result.getJobName());
    }

    // TODO @Test
    void create() {
        WireMock.stubFor(post("/jobs-service/v1/job-executions/create").willReturn(jsonResponse("1", 201)));

        Long id = client.create(new JobExecutionCreateRequest().jobName("testJob"));

        assertEquals(1L, id);
    }

    @Test
    void finish() {
        WireMock.stubFor(post("/jobs-service/v1/job-executions/finish").willReturn(noContent()));

        assertDoesNotThrow(() ->
            client.finish(new JobExecutionFinishRequest().jobExecutionId(1L).success(true))
        );
    }

    @Test
    void message() {
        WireMock.stubFor(post("/jobs-service/v1/job-executions/message").willReturn(noContent()));

        assertDoesNotThrow(() ->
            client.message(new JobExecutionMessageRequest().jobExecutionId(1L).message("test"))
        );
    }

    // TODO @Test
    void getJobName() {
        var jobExecution = new JobExecution().jobName("testJob").id(1L);
        WireMock.stubFor(get("/jobs-service/v1/job-executions/" + jobExecution.getId() + "/job-name").willReturn(jsonResponse(jobExecution.getJobName(), 200)));

        var result = client.getJobName(1);

        assertEquals(jobExecution.getJobName(), result);
    }

    // TODO @Test
    void authenticate_exception() {
        // authentication returns 200 but no token
        WireMock.stubFor(post("/jobs-service/v1/auth").willReturn(ok()));

        assertThrows(ServiceAuthenticationException.class,
            () -> client.create(new JobExecutionCreateRequest().jobName("testJob")));
    }

    private String jwt() {
        return JWT.create()
            .withExpiresAt(Instant.now().plusSeconds(60))
            .sign(Algorithm.HMAC256("secret"));
    }

}
