package khaos.project.task6.dto;

import jakarta.persistence.Id;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.LocalDate;

@Builder
public record TaskRequest(
        @NotBlank(message = "Title cannot be empty") String title,
        @NotNull(message = "Due date is required") @FutureOrPresent(message = "Task due date must be today or in the future") LocalDate dueDate
) {}
