package com.edwin.BackendToDo.Services;


import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

import ch.qos.logback.core.net.SyslogOutputStream;
import com.edwin.BackendToDo.model.Todo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.edwin.BackendToDo.model.Task;
import com.edwin.BackendToDo.repository.TaskRepository;

@Service
public class TaskServices {

	@Autowired
	TaskRepository taskRepository;
	
	public List<Task> getAllTasks() {
		List<Task> allTask = taskRepository.findAll();
		return allTask;
	}
	
	public void createTask(Task task) {
		taskRepository.save(task);
	}
	
	public Task getTaskByTaskId(int taskId) {
		Task task = taskRepository.findTaskByTaskId(taskId);
		return task;
	}

	public List<Task> getTodayTask() {
		List<Task> todayTask = new ArrayList<>();
		return todayTask;
	}
}
