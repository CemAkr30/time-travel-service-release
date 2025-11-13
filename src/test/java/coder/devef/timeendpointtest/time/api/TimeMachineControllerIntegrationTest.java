package coder.devef.timeendpointtest.time.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.UUID;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import coder.devef.timeendpointtest.sample.ReportService;
import coder.devef.timeendpointtest.time.TimeMachineService;

@SpringBootTest
@AutoConfigureMockMvc
class TimeMachineControllerIntegrationTest {

    private static final Path STATE_FILE_PATH = Path.of(System.getProperty("java.io.tmpdir"),
            "time-endpoint-test",
            UUID.randomUUID() + "-state.json");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ReportService reportService;

    @Autowired
    private TimeMachineService timeMachineService;

    @BeforeAll
    static void ensureDirectoryExists() throws Exception {
        Files.createDirectories(STATE_FILE_PATH.getParent());
        Files.deleteIfExists(STATE_FILE_PATH);
    }

    @AfterAll
    static void cleanup() throws Exception {
        Files.deleteIfExists(STATE_FILE_PATH);
    }

    @DynamicPropertySource
    static void registerProperties(DynamicPropertyRegistry registry) {
        registry.add("app.time-machine.state-file", () -> STATE_FILE_PATH.toString());
    }

    @Test
    void travelsInTimeAndResetsCorrectly() throws Exception {
        var targetDateTime = OffsetDateTime.parse("2030-05-12T09:30:00+03:00");

        mockMvc.perform(post("/api/v1/time-machine")
                        .contentType("application/json")
                        .content("""
                                {"targetDateTime":"2030-05-12T09:30:00+03:00"}
                                """))
                .andExpect(status().isAccepted());

        var responseJson = mockMvc.perform(get("/api/v1/time-machine"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode response = objectMapper.readTree(responseJson);
        assertThat(OffsetDateTime.parse(response.get("virtualDateTime").asText())).isEqualTo(targetDateTime);
        assertThat(response.get("zoneId").asText()).isEqualTo("+03:00");
        assertThat(timeMachineService.status().zoneId().getId()).isEqualTo("+03:00");

        var reportedTimestamp = reportService.generateReportTimestamp();
        assertThat(reportedTimestamp).isEqualTo(targetDateTime);

        assertThat(Files.exists(STATE_FILE_PATH)).isTrue();

        mockMvc.perform(delete("/api/v1/time-machine"))
                .andExpect(status().isNoContent());

        var afterReset = reportService.generateReportTimestamp();
        var now = OffsetDateTime.now();
        assertThat(Duration.between(now.toInstant(), afterReset.toInstant()).abs()).isLessThan(Duration.ofSeconds(3));
        assertThat(Files.exists(STATE_FILE_PATH)).isFalse();
    }
}

