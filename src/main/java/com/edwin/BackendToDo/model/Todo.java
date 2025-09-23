package com.edwin.BackendToDo.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Todo {

    private Long id;
    private String name;
    private String description;
    private int userId;

}
