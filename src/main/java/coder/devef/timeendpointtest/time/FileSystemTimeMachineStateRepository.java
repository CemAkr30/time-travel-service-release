package coder.devef.timeendpointtest.time;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

@Component
class FileSystemTimeMachineStateRepository implements TimeMachineStateRepository {

    private static final Logger log = LoggerFactory.getLogger(FileSystemTimeMachineStateRepository.class);

    private final ObjectMapper objectMapper;
    private final Path stateFile;

    FileSystemTimeMachineStateRepository(ObjectMapper objectMapper, TimeMachineProperties properties) {
        this.objectMapper = objectMapper.copy().registerModule(new JavaTimeModule());
        this.stateFile = properties.getStateFile();
    }

    @Override
    public Optional<TimeMachineState> load() {
        if (!Files.exists(stateFile)) {
            return Optional.empty();
        }
        try {
            var dto = objectMapper.readValue(stateFile.toFile(), TimeMachineStateDto.class);
            return Optional.of(new TimeMachineState(dto.instant(), dto.zoneId()));
        } catch (IOException e) {
            log.warn("Failed to load time-machine state from {}. Falling back to system time.", stateFile, e);
            return Optional.empty();
        }
    }

    @Override
    public void persist(TimeMachineState state) {
        try {
            Files.createDirectories(stateFile.getParent());
            var dto = new TimeMachineStateDto(state.instant(), state.zoneId());
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(stateFile.toFile(), dto);
        } catch (IOException e) {
            log.error("Unable to persist time-machine state to {}", stateFile, e);
            throw new IllegalStateException("Failed to persist time-machine state", e);
        }
    }

    @Override
    public void delete() {
        try {
            Files.deleteIfExists(stateFile);
        } catch (IOException e) {
            log.warn("Failed to delete time-machine state file {}", stateFile, e);
        }
    }

    private record TimeMachineStateDto(Instant instant, ZoneId zoneId) {
    }
}

