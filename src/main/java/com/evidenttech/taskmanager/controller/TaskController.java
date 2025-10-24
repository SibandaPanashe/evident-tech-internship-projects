package com.evidenttech.taskmanager.controller;

import com.evidenttech.taskmanager.dto.TaskDto;
import com.evidenttech.taskmanager.service.TaskService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tasks")
public class TaskController {


    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    /**
     * GET /api/v1/tasks
     * @return List of all tasks.
     */
    @GetMapping
    public ResponseEntity<List<TaskDto>> getAllTasks() {
        List<TaskDto> tasks = taskService.findAllTasks();
        return ResponseEntity.ok(tasks);
    }

    /**
     * GET /api/v1/tasks/{id}
     * @param id The ID of the task to retrieve.
     * @return The task with the specified ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<TaskDto> getTaskById(@PathVariable Long id) {
        // Service will throw EntityNotFoundException if not found,
        // which will be handled by a global exception handler (not included for brevity).
        TaskDto task = taskService.findTaskById(id);
        return ResponseEntity.ok(task);
    }

    /**
     * POST /api/v1/tasks
     * @param taskDto The task to create.
     * @return The newly created task.
     */
    @PostMapping
    public ResponseEntity<TaskDto> createTask(@RequestBody TaskDto taskDto) {
        TaskDto createdTask = taskService.createTask(taskDto);
        return new ResponseEntity<>(createdTask, HttpStatus.CREATED);
    }

    /**
     * PUT /api/v1/tasks/{id}
     * @param id The ID of the task to update.
     * @param taskDto The updated task data.
     * @return The updated task.
     */
    @PutMapping("/{id}")
    public ResponseEntity<TaskDto> updateTask(@PathVariable Long id, @RequestBody TaskDto taskDto) {
        TaskDto updatedTask = taskService.updateTask(id, taskDto);
        return ResponseEntity.ok(updatedTask);
    }

    /**
     * DELETE /api/v1/tasks/{id}
     * @param id The ID of the task to delete.
     * @return No content.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }
}
