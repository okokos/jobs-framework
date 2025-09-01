package nl.ivho.library.jobs.test;

import nl.ivho.library.jobs.JobsTestApplication;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@TestProfile
@SpringBootTest(classes = JobsTestApplication.class)
@ExtendWith(MockitoExtension.class)
public @interface JobsTest {
}
