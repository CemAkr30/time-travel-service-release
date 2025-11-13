package coder.devef.timeendpointtest.time;

import java.time.Instant;
import java.time.ZoneId;

public record TimeMachineStatus(Instant currentInstant, ZoneId zoneId) {
}

