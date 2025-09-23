package com.edwin.BackendToDo.Services;


import com.edwin.BackendToDo.model.Todo;
import com.edwin.BackendToDo.model.TodoItem;
import com.edwin.BackendToDo.model.TodoItemDTO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

@Service
public class TodoService {

    Map<String, List<TodoItem>> todoItems = null;
    Map<String, List<Todo>> todoLists = null;
    public TodoService() throws SQLException {


    }

    public List<String> getDistributedNodes() {
        return Arrays.asList("shard_1", "shard_2");
    }



    // Future of 10 queries based on the UUID of the todolist and get the top 10 of each
    // then combine them using a min prio queue
    public List<TodoItemDTO> getTopTodoItems(Long userId) {
        return getTopTodoItems(userId, 10);
    }

    public List<TodoItemDTO> getTopTodoItems(Long userId, int topN) {
        // TODO: Replace mocked list with repository-backed query when available
        List<TodoItem> items = new ArrayList<>();

        // sort by score descending and take topN
        return items.stream()
                .sorted(Comparator.comparingInt(TodoItem::getScore).reversed())
                .limit(topN)
                .map(TodoItem::convertToDTO)
                .collect(Collectors.toList());

    }


    public List<TodoItem> queryItems(String node, String condition, Object... params) {
        List<TodoItem> todoItems = new ArrayList<>();


        return todoItems;
    }


    private List<Long> queryNode(String node, String condition, Object... params) {
        List<Long> listIds = new ArrayList<>();


        return listIds;
    }

}
