package nl.ivho.library.jobs.model;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobExecutionMessage {

    private Long id;
    private JobExecution jobExecution;
    private LocalDateTime createdAt;
    private String message;

}
