package coder.devef.timeendpointtest.time;

import java.time.Instant;
import java.time.ZoneId;

record TimeMachineState(Instant instant, ZoneId zoneId) {
}

