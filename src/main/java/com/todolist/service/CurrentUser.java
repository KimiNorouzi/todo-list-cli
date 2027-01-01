package com.todolist.service;

/** The only thing list and task operations need to know about login. */
public interface CurrentUser {

    /**
     * @return the id of the signed-in user
     * @throws NotLoggedInException if nobody is signed in
     */
    long requireId();
}
