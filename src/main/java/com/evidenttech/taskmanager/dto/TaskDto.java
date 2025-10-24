package com.evidenttech.taskmanager.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
public class TaskDto {

    // By implementing Serializable, we give a hint to the serializer.
    // We will be using JSON serialization, but this is good practice.
    private static final long serialVersionUID = 1L;

    private Long id;
    private String title;
    private String description;
    private LocalDate dueDate;
    private boolean completed;
}
