package khaos.project.task6.service;

import khaos.project.task6.dto.CalendarItem;
import khaos.project.task6.dto.MeetingRequest;
import khaos.project.task6.dto.TaskRequest;
import khaos.project.task6.entity.Meeting;
import khaos.project.task6.entity.Task;
import khaos.project.task6.repository.MeetingRepository;
import khaos.project.task6.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlannerService {

    private final MeetingRepository meets;
    private final TaskRepository tasks;

    public List<Task> getAllTasks() {
        return tasks.findAll();
    }

    public List<Meeting> getAllMeeting(){

        return meets.findAll();
    }

    @Transactional
    public Task createTask(TaskRequest taskRequest){
        Task task = new Task();
        task.setTitle(taskRequest.title());
        task.setDueDate(taskRequest.dueDate());
        return tasks.save(task);
    }

    @Transactional
    public Task completeTask(Long id){
        Task task = tasks.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));
        task.setCompleted(true);
        tasks.save(task);
        return task;
    }

    @Transactional
    public Meeting createMeeting(MeetingRequest request) {
        Task relatedTask = tasks.findById(request.taskId())
                .orElseThrow(() -> new IllegalArgumentException("Task not found with ID: " + request.taskId()));

        Meeting meeting = new Meeting();
        meeting.setRelatedTask(relatedTask);
        meeting.setMeetingDate(request.meetingDate());
        meeting.setMeetingTime(request.meetingTime());
        meeting.setAttendees(request.attendees());

        return meets.save(meeting);
    }

    // Fetches and combines tasks and meetings for the UI Calendar
    public List<CalendarItem> getCalendarItems() {
        List<CalendarItem> items = new ArrayList<>();

        // 1. Get Completed Tasks
        tasks.findByIsCompletedTrue().forEach(task -> {
            items.add(new CalendarItem(
                    "TASK",
                    "Completed Task: " + task.getTitle() + " (Due: " + task.getDueDate() + ")",
                    task.getDueDate()
            ));
        });

        // 2. Get Scheduled Meetings
        meets.findAll().forEach(meeting -> {
            items.add(new CalendarItem(
                    "MEETING",
                    "Meeting: " + meeting.getRelatedTask().getTitle() + " on " +
                            meeting.getMeetingDate() + " at " + meeting.getMeetingTime() +
                            " with " + meeting.getAttendees(),
                    meeting.getMeetingDate()
            ));
        });

        // 3. Sort by date chronologically
        items.sort(Comparator.comparing(CalendarItem::date));
        return items;
    }
}
