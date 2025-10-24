package com.evidenttech.taskmanager.service;

import com.evidenttech.taskmanager.dto.TaskDto;
import com.evidenttech.taskmanager.entity.TaskEntity;
import com.evidenttech.taskmanager.repository.TaskRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskService {
    // Define cache names
    public static final String CACHE_NAME_TASKS = "tasks";
    public static final String CACHE_NAME_TASK_ID = "task";

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    /**
     * Finds all tasks.
     * Caches the result in the 'tasks' cache.
     */
    @Cacheable(value = CACHE_NAME_TASKS)
    public List<TaskDto> findAllTasks() {
        // Simulate slowness for cache demonstration (optional)
        // try { Thread.sleep(2000); } catch (InterruptedException e) {}

        return taskRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Finds a single task by its ID.
     * Caches the result in the 'task' cache, using the ID as the key.
     */
    @Cacheable(value = CACHE_NAME_TASK_ID, key = "#id")
    public TaskDto findTaskById(Long id) {
        TaskEntity entity = taskRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Task not found with id: " + id));
        return convertToDto(entity);
    }

    /**
     * Creates a new task.
     * Evicts the 'tasks' cache (list of all tasks) because it is now stale.
     */
    @CacheEvict(value = CACHE_NAME_TASKS, allEntries = true)
    public TaskDto createTask(TaskDto taskDto) {
        TaskEntity entity = convertToEntity(taskDto);
        // Ensure ID is null for a new entity to avoid update
        entity.setId(null);
        TaskEntity savedEntity = taskRepository.save(entity);
        return convertToDto(savedEntity);
    }

    /**
     * Updates an existing task.
     * - @CachePut: Updates the specific entry in the 'task' cache.
     * - @CacheEvict: Evicts the 'tasks' (all tasks) cache because the list is stale.
     */
    @Caching(
            put = {
                    @CachePut(value = CACHE_NAME_TASK_ID, key = "#id")
            },
            evict = {
                    @CacheEvict(value = CACHE_NAME_TASKS, allEntries = true)
            }
    )
    public TaskDto updateTask(Long id, TaskDto taskDto) {
        if (!taskRepository.existsById(id)) {
            throw new EntityNotFoundException("Task not found with id: " + id);
        }
        TaskEntity entity = convertToEntity(taskDto);
        entity.setId(id); // Set the ID for the update
        TaskEntity updatedEntity = taskRepository.save(entity);
        return convertToDto(updatedEntity);
    }

    /**
     * Deletes a task by its ID.
     * - @CacheEvict (task): Removes the specific task from the 'task' cache.
     * - @CacheEvict (tasks): Evicts the 'tasks' (all tasks) cache.
     */
    @Caching(
            evict = {
                    @CacheEvict(value = CACHE_NAME_TASK_ID, key = "#id"),
                    @CacheEvict(value = CACHE_NAME_TASKS, allEntries = true)
            }
    )
    public void deleteTask(Long id) {
        if (!taskRepository.existsById(id)) {
            throw new EntityNotFoundException("Task not found with id: " + id);
        }
        taskRepository.deleteById(id);
    }

    // --- Helper Methods ---

    private TaskDto convertToDto(TaskEntity entity) {
        TaskDto dto = new TaskDto();
        BeanUtils.copyProperties(entity, dto);
        return dto;
    }

    private TaskEntity convertToEntity(TaskDto dto) {
        TaskEntity entity = new TaskEntity();
        BeanUtils.copyProperties(dto, entity);
        return entity;
    }
}
