package coder.devef.timeendpointtest.time;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.ZoneId;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.time-machine")
public class TimeMachineProperties {

    /**
     * File used to persist the virtual clock state between application restarts.
     */
    private Path stateFile = Paths.get("var/time-machine/state.json");

    /**
     * Default zone used when no explicit zone is supplied with the request.
     */
    private ZoneId defaultZone = ZoneId.systemDefault();

    public Path getStateFile() {
        return stateFile;
    }

    public void setStateFile(Path stateFile) {
        this.stateFile = stateFile;
    }

    public ZoneId getDefaultZone() {
        return defaultZone;
    }

    public void setDefaultZone(ZoneId defaultZone) {
        this.defaultZone = defaultZone;
    }
}

