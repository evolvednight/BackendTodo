package com.edwin.BackendToDo.model;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TodoItemDTO {

    private String id;
    private String name;
    private String description;
    private int score;

}
