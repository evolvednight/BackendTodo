package com.edwin.BackendToDo.model;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.Getter;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
public class TodoItemDTO {

    private String id;
    private String name;
    private String description;
    private int score;

}
