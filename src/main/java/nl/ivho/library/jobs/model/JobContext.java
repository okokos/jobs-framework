package nl.ivho.library.jobs.model;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class JobContext {

    private Long jobExecutionId;

    @Getter
    @Setter(AccessLevel.PACKAGE)
    private Exception exception;

    private boolean ignoreConcurrencyPolicy = false;

    private final Set<Attribute<?>> attributes = new HashSet<>();

    public long getJobExecutionId() {
        Objects.requireNonNull(jobExecutionId, "jobExecutionId not set");
        return jobExecutionId;
    }

    public <T> JobContext setAttribute(String name, T value) {
        Objects.requireNonNull(name, "name must not be null");

        if (findAttribute(name) != null) {
            removeAttribute(name);
        }
        if (value != null) {
            this.attributes.add(new Attribute<>(name, value));
        }

        return this;
    }

    @SuppressWarnings("unchecked")
    public <T> T getAttribute(String name) {
        Objects.requireNonNull(name, "name must not be null");
        Attribute<?> attribute = findAttribute(name);
        if (attribute != null) {
            return (T) attribute.value();
        }
        return null;
    }

    public JobContext removeAttribute(String name) {
        Objects.requireNonNull(name, "name must not be null");
        Attribute<?> attribute = findAttribute(name);
        if (attribute != null) {
            this.attributes.remove(attribute);
        }
        return this;
    }

    public boolean hasAttribute(String name) {
        return this.attributes.stream()
            .anyMatch(attribute -> attribute.name().equals(name));
    }

    public String[] getAttributeNames() {
        return this.attributes.stream()
            .map(Attribute::name)
            .toArray(String[]::new);
    }

    private Attribute<?> findAttribute(String name) {
        Objects.requireNonNull(name, "name must not be null");
        return attributes.stream()
            .filter(attribute -> attribute.name().equals(name))
            .findFirst()
            .orElse(null);
    }

    Long jobExecutionId() {
        return jobExecutionId;
    }

    void jobExecutionId(long jobExecutionId) {
        this.jobExecutionId = jobExecutionId;
    }

    public boolean ignoreConcurrencyPolicy() {
        return ignoreConcurrencyPolicy;
    }

    public JobContext ignoreConcurrencyPolicy(boolean ignoreConcurrencyPolicy) {
        this.ignoreConcurrencyPolicy = ignoreConcurrencyPolicy;
        return this;
    }

    public record Attribute<T>(String name, T value) {
        public Attribute {
            Objects.requireNonNull(name, "name must not be null");
            Objects.requireNonNull(value, "value must not be null");
        }
    }

}
