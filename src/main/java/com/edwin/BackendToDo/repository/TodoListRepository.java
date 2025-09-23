package com.edwin.BackendToDo.repository;


import com.edwin.BackendToDo.model.Todo;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
public interface TodoListRepository {

    List<Todo> findByUserId(int userId);

    void save(Todo todo);


}
