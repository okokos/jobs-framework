package nl.ivho.library.jobs.model;

import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobExecution {

    private Long id;
    private String jobName;
    private LocalDateTime createdAt;
    private LocalDateTime finishedAt;
    private Long duration;
    private Boolean success;
    @Builder.Default
    private List<JobExecutionMessage> messages = new ArrayList<>();

    public JobExecution addMessage(JobExecutionMessage message) {
        message.setJobExecution(this);
        messages.add(message);
        return this;
    }

}
