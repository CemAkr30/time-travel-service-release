package coder.devef.timeendpointtest.time;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * A {@link Clock} implementation that delegates to an underlying {@link Clock}
 * which can be swapped at runtime. Marked as {@link Primary} so injecting
 * {@link Clock} anywhere in the application automatically uses the managed
 * clock.
 */
@Component
@Primary
class TimeMachineClock extends Clock {

    private final AtomicReference<Clock> delegate = new AtomicReference<>(Clock.systemDefaultZone());

    void configure(Clock clock) {
        delegate.set(Objects.requireNonNull(clock, "clock"));
    }

    @Override
    public ZoneId getZone() {
        return delegate.get().getZone();
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return delegate.get().withZone(zone);
    }

    @Override
    public Instant instant() {
        return delegate.get().instant();
    }
}

