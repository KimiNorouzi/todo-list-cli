package com.todolist.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import com.todolist.model.PasswordHash;
import com.todolist.model.User;
import com.todolist.model.Username;

import org.junit.Test;

/** The promises of {@link UserRepository}. Every implementation must pass the same tests. */
public abstract class UserRepositoryContractTest {

    protected abstract UserRepository createRepository();

    private final UserRepository repository = createRepository();

    @Test
    public void userIsFoundByExactNameOnly() {
        User kimia = new User(repository.nextId(), new Username("kimia"), new PasswordHash("x"));
        repository.save(kimia);
        assertEquals(kimia, repository.findByUsername(new Username("kimia")).orElseThrow());
        assertTrue(repository.findByUsername(new Username("sara")).isEmpty());
        assertNotEquals(kimia.getId(), repository.nextId());
    }
}
