package com.edwin.BackendToDo.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;

import java.util.Date;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class TodoItem {

    // ID, Name, Description, Score, Status, CreatedAT, UpdatedAT, and UserID
    private Long id;
    private String name;
    private String userName;
    private String description;
    private int score;
    private String status;
    private Date createdAt;
    private Date updatedAt;
    private int userId;


    public TodoItemDTO convertToDTO() {
        return TodoItemDTO.builder()
                .id(this.id.toString())
                .name(this.name)
                .description(this.description)
                .score(this.score)
                .build();
    }

}