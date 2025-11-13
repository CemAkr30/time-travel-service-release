package coder.devef.timeendpointtest.time.api;

import java.time.OffsetDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import coder.devef.timeendpointtest.time.TimeMachineService;
import coder.devef.timeendpointtest.time.TimeMachineStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@RestController
@RequestMapping("/api/v1/time-machine")
@Validated
public class TimeMachineController {

    private final TimeMachineService timeMachineService;

    TimeMachineController(TimeMachineService timeMachineService) {
        this.timeMachineService = timeMachineService;
    }

    @GetMapping
    TimeMachineStatusResponse currentStatus() {
        var status = timeMachineService.status();
        return new TimeMachineStatusResponse(status);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    void travel(@Valid @RequestBody TimeTravelRequest request) {
        timeMachineService.travelTo(request.targetDateTime());
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void reset() {
        timeMachineService.reset();
    }

    public record TimeMachineStatusResponse(OffsetDateTime virtualDateTime, String zoneId) {
        public TimeMachineStatusResponse(TimeMachineStatus status) {
            this(OffsetDateTime.ofInstant(status.currentInstant(), status.zoneId()), status.zoneId().getId());
        }
    }

    public record TimeTravelRequest(@NotNull OffsetDateTime targetDateTime) {
    }
}

