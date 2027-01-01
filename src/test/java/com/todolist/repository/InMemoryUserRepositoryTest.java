package com.todolist.repository;

import com.todolist.repository.memory.InMemoryUserRepository;

public class InMemoryUserRepositoryTest extends UserRepositoryContractTest {

    @Override
    protected UserRepository createRepository() {
        return new InMemoryUserRepository();
    }
}
