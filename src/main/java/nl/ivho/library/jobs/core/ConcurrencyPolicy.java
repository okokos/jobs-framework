package nl.ivho.library.jobs.core;

import lombok.EqualsAndHashCode;
import lombok.ToString;

import java.time.Duration;
import java.time.temporal.TemporalAmount;

/**
 * Een beleid voor het aantal gelijktijdige uitvoeringen van een job.
 */
@EqualsAndHashCode
@ToString
public final class ConcurrencyPolicy {

    /**
     * Maximaal 1 gelijktijdige uitvoering over een onbeperkte periode.
     */
    public static final ConcurrencyPolicy ONE = ConcurrencyPolicy.of(1);

    /**
     * Onbeperkt aantal gelijktijdige uitvoeringen.
     */
    public static final ConcurrencyPolicy UNLIMITED = ConcurrencyPolicy.of(0);

    /**
     * Maximaal 1 gelijktijdige uitvoering per 24 uur.
     */
    public static final ConcurrencyPolicy ONE_PER_24_HOURS = ConcurrencyPolicy.of(1, Duration.ofHours(24));

    /**
     * Het standaard beleid.
     */
    public static final ConcurrencyPolicy DEFAULT = ONE_PER_24_HOURS;

    private final int maxConcurrentJobs;
    private final TemporalAmount validationPeriod;

    /**
     * Maakt een nieuw beleid.
     *
     * @param maxConcurrentJobs Het maximaal aantal gelijktijdige uitvoeringen, of 0 voor onbeperkt.
     * @return Het beleid.
     */
    public static ConcurrencyPolicy of(int maxConcurrentJobs) {
        return new ConcurrencyPolicy(maxConcurrentJobs, null);
    }

    /**
     * Maakt een nieuw beleid.
     *
     * @param maxConcurrentJobs Het maximaal aantal gelijktijdige uitvoeringen, of 0 voor onbeperkt.
     * @param validationPeriod  De periode waarover het maximaal aantal gelijktijdige uitvoeringen geldt.
     *                          {@code null} voor onbeperkt.
     * @return Het beleid.
     */
    public static ConcurrencyPolicy of(int maxConcurrentJobs, TemporalAmount validationPeriod) {
        return new ConcurrencyPolicy(maxConcurrentJobs, validationPeriod);
    }

    private ConcurrencyPolicy(int maxConcurrentJobs, TemporalAmount validationPeriod) {
        if (maxConcurrentJobs < 0) {
            throw new IllegalArgumentException("maxConcurrentJobs must be > 0 or 0 for unlimited");
        }
        this.maxConcurrentJobs = maxConcurrentJobs;
        this.validationPeriod = validationPeriod;
    }

    public int maxConcurrentJobs() {
        return maxConcurrentJobs;
    }

    public TemporalAmount validationPeriod() {
        return validationPeriod;
    }

}
