package com.edwin.BackendToDo.controller;

import com.edwin.BackendToDo.Services.TodoService;
import com.edwin.BackendToDo.model.TodoItemDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;


@RestController
public class TodoController {

    @Autowired
    private TodoService todoService;

    // Query todo items by highest priority (score), optionally limit with topN
    @GetMapping("/todos/top")
    public List<TodoItemDTO> getTopTodos(
            @RequestParam("userId") Long userId,
            @RequestParam(value = "topN", required = false, defaultValue = "10") int topN
    ) {
        return todoService.getTopTodoItems(userId, topN);
    }
}

