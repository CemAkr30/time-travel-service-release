package coder.devef.timeendpointtest.time;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(TimeMachineProperties.class)
public class TimeMachineConfiguration {
}

