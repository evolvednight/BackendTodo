package com.edwin.BackendToDo.repository;

import org.springframework.stereotype.Repository;

import com.edwin.BackendToDo.model.User;


@Repository
public interface UserRepository {
	User findUserByUserId(int UserId);
	void save(User user);
}
