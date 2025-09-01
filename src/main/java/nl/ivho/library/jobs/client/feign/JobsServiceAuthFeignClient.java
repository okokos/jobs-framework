package nl.ivho.library.jobs.client.feign;

import nl.ivho.services.jobs.api.gen.model.Authentication;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "jobs-authentication-service", url = "${jobs.service.url}" ,
        configuration = JobsServiceClientConfiguration.class)
public interface JobsServiceAuthFeignClient {

    @PostMapping("/v1/auth")
    ResponseEntity<Void> authenticate(Authentication authentication);

}
