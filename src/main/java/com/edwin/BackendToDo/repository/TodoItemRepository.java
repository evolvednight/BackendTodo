package com.edwin.BackendToDo.repository;


import com.edwin.BackendToDo.model.TodoItem;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface TodoItemRepository {


    List<TodoItem> findByTodoListId(int todoListId);

    List<TodoItem> findByTodoListIds(List<Integer> todoListIds);

    void save(TodoItem todoItem);


}
