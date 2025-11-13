package coder.devef.timeendpointtest.time;

import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Objects;

import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

@Service
public class TimeMachineService {

    private final TimeMachineClock adjustableClock;
    private final TimeMachineStateRepository stateRepository;
    private final TimeMachineProperties properties;

    public TimeMachineService(TimeMachineClock adjustableClock,
                              TimeMachineStateRepository stateRepository,
                              TimeMachineProperties properties) {
        this.adjustableClock = adjustableClock;
        this.stateRepository = stateRepository;
        this.properties = properties;
    }

    @PostConstruct
    void initialize() {
        var state = stateRepository.load();
        if (state.isPresent()) {
            var loadedState = state.get();
            adjustableClock.configure(Clock.fixed(loadedState.instant(), loadedState.zoneId()));
        } else {
            configureSystemClock();
        }
    }

    public OffsetDateTime currentDateTime() {
        return OffsetDateTime.now(adjustableClock);
    }

    public void travelTo(OffsetDateTime targetDateTime) {
        Objects.requireNonNull(targetDateTime, "targetDateTime");
        applyState(new TimeMachineState(targetDateTime.toInstant(), targetDateTime.getOffset()));
    }

    public void travelTo(Instant instant, ZoneId zoneId) {
        applyState(new TimeMachineState(instant, zoneId));
    }

    public void reset() {
        configureSystemClock();
        stateRepository.delete();
    }

    private void applyState(TimeMachineState state) {
        adjustableClock.configure(Clock.fixed(state.instant(), state.zoneId()));
        stateRepository.persist(state);
    }

    private void configureSystemClock() {
        adjustableClock.configure(Clock.system(properties.getDefaultZone()));
    }

    public TimeMachineStatus status() {
        return new TimeMachineStatus(adjustableClock.instant(), adjustableClock.getZone());
    }
}

