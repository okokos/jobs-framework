package nl.ivho.library.jobs.service;

import org.slf4j.LoggerFactory;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;
import org.slf4j.helpers.FormattingTuple;
import org.slf4j.helpers.MessageFormatter;

import java.io.PrintWriter;
import java.io.StringWriter;

public abstract class MessagingJobExecutionService implements InternalJobExecutionService {

    private static final Marker JOB_EXECUTION_MESSAGE = MarkerFactory.getMarker("JOB_EXECUTION_MESSAGE");

    @Override
    public final void log(long jobExecutionId, String message, Object... arguments) {
        // add message to standard log under the job name with marker
        LoggerFactory.getLogger(getJobName(jobExecutionId))
            .info(JOB_EXECUTION_MESSAGE, message, arguments);

        // add message to job execution
        message(jobExecutionId, formatMessage(message, arguments));
    }

    protected abstract void message(long jobExecutionId, String message);

    protected abstract String getJobName(long jobExecutionId);

    private String formatMessage(String message, Object... arguments) {
        FormattingTuple format = MessageFormatter.arrayFormat(message, arguments);
        StringBuilder formattedMessage = new StringBuilder(format.getMessage());
        if (format.getThrowable() != null) {
            StringWriter sw = new StringWriter();
            format.getThrowable().printStackTrace(new PrintWriter(sw));
            formattedMessage.append("\n").append(sw);
        }
        return formattedMessage.toString();
    }

}
