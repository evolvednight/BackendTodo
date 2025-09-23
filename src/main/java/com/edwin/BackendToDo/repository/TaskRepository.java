package com.edwin.BackendToDo.repository;

import org.springframework.stereotype.Repository;

import com.edwin.BackendToDo.model.Task;

import java.util.Date;
import java.util.List;

@Repository
public interface TaskRepository {
	List<Task> findAll();
	void save(Task task);
	Task findTaskByTaskId(int id);
	List<Task> findTaskByDate(Date date);
}
