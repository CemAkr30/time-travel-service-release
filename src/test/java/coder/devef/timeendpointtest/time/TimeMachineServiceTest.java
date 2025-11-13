package coder.devef.timeendpointtest.time;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Optional;

import org.junit.jupiter.api.Test;

class TimeMachineServiceTest {

    @Test
    void fixedClockKeepsZone() {
        var clock = Clock.fixed(Instant.parse("2030-05-12T06:30:00Z"), ZoneOffset.ofHours(3));
        assertThat(clock.getZone().getId()).isEqualTo("+03:00");
    }

    @Test
    void offsetDateTimeRetainsOffset() {
        var dateTime = java.time.OffsetDateTime.parse("2030-05-12T09:30:00+03:00");
        assertThat(dateTime.getOffset().getId()).isEqualTo("+03:00");
    }

    @Test
    void serviceSetsClockWithProvidedOffset() {
        var properties = new TimeMachineProperties();
        properties.setDefaultZone(ZoneId.of("Europe/Istanbul"));

        var clock = new TimeMachineClock();
        var repository = new InMemoryRepository();
        var service = new TimeMachineService(clock, repository, properties);

        service.initialize();

        var target = java.time.OffsetDateTime.parse("2030-05-12T09:30:00+03:00");
        service.travelTo(target);

        assertThat(clock.getZone().getId()).isEqualTo("+03:00");
        assertThat(service.status().zoneId().getId()).isEqualTo("+03:00");
        assertThat(repository.state).isPresent();
        assertThat(repository.state.get().zoneId().getId()).isEqualTo("+03:00");
    }

    private static final class InMemoryRepository implements TimeMachineStateRepository {
        private Optional<TimeMachineState> state = Optional.empty();

        @Override
        public Optional<TimeMachineState> load() {
            return state;
        }

        @Override
        public void persist(TimeMachineState state) {
            this.state = Optional.of(state);
        }

        @Override
        public void delete() {
            this.state = Optional.empty();
        }
    }
}

