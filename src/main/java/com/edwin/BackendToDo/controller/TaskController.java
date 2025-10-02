package com.edwin.BackendToDo.controller;

import com.edwin.BackendToDo.Services.TaskServices;
import com.edwin.BackendToDo.model.Task;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import com.edwin.BackendToDo.model.ot.ApplyTextOperationRequest;

import java.util.List;

@RestController
public class TaskController {


    @Autowired
    TaskServices taskServices;

    // return all tasks
    @GetMapping("/tasks")
    public List<Task> getAllTasks() {
        return taskServices.getAllTasks();
    }

    // create task (initializes CRDT metadata if missing)
    @PostMapping("/tasks")
    public void createTask(@RequestBody Task task) {
        taskServices.createTask(task);
    }

    // local update with metadata bump
    @PutMapping("/tasks/{taskId}")
    public Task updateTask(@PathVariable int taskId, @RequestBody Task task, @RequestHeader(value = "X-Actor", required = false) String actor) {
        task.setTaskId(taskId);
        return taskServices.updateTaskLocally(task, actor != null ? actor : "unknown");
    }

    // CRDT merge endpoint for syncing remote state
    @PostMapping("/tasks/merge")
    public Task mergeTask(@RequestBody Task incoming) {
        return taskServices.mergeTask(incoming);
    }

    // Apply text OT to description via REST
    @PostMapping("/tasks/{taskId}/ot")
    public Task applyTextOperation(@PathVariable int taskId, @RequestBody ApplyTextOperationRequest req, @RequestHeader(value = "X-Actor", required = false) String actor) {
        req.setTaskId(taskId);
        return taskServices.applyDescriptionOperation(taskId, req.getOperation(), actor != null ? actor : "rest-ot");
    }

    
    @MessageMapping("/tasks.update")
    @SendTo("/topic/tasks")
    public Task updateTaskMessage(Task task) {
        return taskServices.updateTaskLocally(task, "stomp");
    }

    // STOMP endpoint to apply text OT: clients send to /app/tasks.ot
    @MessageMapping("/tasks.ot")
    @SendTo("/topic/tasks")
    public Task applyTextOperationMessage(ApplyTextOperationRequest req) {
        return taskServices.applyDescriptionOperation(req.getTaskId(), req.getOperation(), "stomp-ot");
    }
    
}
