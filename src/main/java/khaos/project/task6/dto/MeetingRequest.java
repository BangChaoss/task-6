package khaos.project.task6.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalTime;

// DTO for accepting Meeting creation JSON
@Builder
public record MeetingRequest(
        @NotNull(message = "Task ID is required") Long taskId,
        @NotNull(message = "Meeting date is required")
        @FutureOrPresent(message = "Meeting date must be today or in the future") LocalDate meetingDate,
        @NotNull(message = "Meeting time is required") @FutureOrPresent(message = "Meeting time must be today or in the future") LocalTime meetingTime,
        String attendees
) {}
