package com.group9.project1;

/** Simple data holder for a user returned by or sent to the database. */
public record User(long id, String firstName, String lastName, String username, String passwordHash) {
}

