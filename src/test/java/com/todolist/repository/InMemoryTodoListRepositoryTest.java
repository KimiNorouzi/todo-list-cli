package com.todolist.repository;

import com.todolist.repository.memory.InMemoryTodoListRepository;

public class InMemoryTodoListRepositoryTest extends TodoListRepositoryContractTest {

    @Override
    protected TodoListRepository createRepository() {
        return new InMemoryTodoListRepository();
    }
}
