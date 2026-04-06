package khaos.project.task6.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalTime;

// DTO for unifying Tasks and Meetings in the Calendar view
@Builder
public record CalendarItem(
        String type, // "TASK" or "MEETING"
        String text, // e.g., "Completed Task: Update Sprint 1"
        LocalDate date
) {}

