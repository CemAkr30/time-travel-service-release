package coder.devef.timeendpointtest.time;

import java.util.Optional;

interface TimeMachineStateRepository {

    Optional<TimeMachineState> load();

    void persist(TimeMachineState state);

    void delete();
}

