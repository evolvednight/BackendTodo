package com.edwin.BackendToDo.controller;

import com.edwin.BackendToDo.Services.TaskServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TaskController {


    @Autowired
    TaskServices taskServices;

    // get all task given a todo id
    @GetMapping("/tasks")
    public String getAllTasks() {
        return "Hello World";
    }




	
}
