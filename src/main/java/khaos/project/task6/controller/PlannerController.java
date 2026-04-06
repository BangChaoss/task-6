package khaos.project.task6.controller;


import jakarta.validation.Valid;
import khaos.project.task6.dto.CalendarItem;
import khaos.project.task6.dto.MeetingRequest;
import khaos.project.task6.dto.TaskRequest;
import khaos.project.task6.entity.*;
import khaos.project.task6.service.PlannerService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // Allows your frontend (like React/Live Server) to call this API without CORS errors
public class PlannerController {

    private final PlannerService plannerService;

    public PlannerController(PlannerService plannerService) {
        this.plannerService = plannerService;
    }

    // 1. GET /api/tasks
    @GetMapping("/tasks")
    public ResponseEntity<List<Task>> getAllTasks() {
        return ResponseEntity.ok(plannerService.getAllTasks());
    }

    // 2. POST /api/tasks
    // @Valid ensures Spring checks the @NotBlank / @NotNull annotations before running the code.
    // If validation fails, it automatically returns a 400 Bad Request.
    @PostMapping("/tasks")
    public ResponseEntity<Task> createTask(@Valid @RequestBody TaskRequest request) {
        Task createdTask = plannerService.createTask(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTask); // Returns 201 Created
    }

    // 3. PUT /api/tasks/{id}/complete
    @PutMapping("/tasks/{id}/complete")
    public ResponseEntity<?> completeTask(@PathVariable Long id) {
        try {
            Task updatedTask = plannerService.completeTask(id);
            return ResponseEntity.ok(updatedTask); // Returns 200 OK
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage()); // Returns 404
        }
    }

    // 4. POST /api/meetings
    @PostMapping("/meetings")
    public ResponseEntity<?> createMeeting(@Valid @RequestBody MeetingRequest request) {
        try {
            Meeting createdMeeting = plannerService.createMeeting(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdMeeting); // Returns 201
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage()); // Returns 404
        }
    }

    // 5. GET /api/calendar
    @GetMapping("/calendar")
    public ResponseEntity<List<CalendarItem>> getCalendarItems() {
        return ResponseEntity.ok(plannerService.getCalendarItems()); // Returns 200 OK
    }
}