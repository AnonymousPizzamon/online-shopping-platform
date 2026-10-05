package edu.utsa.cs3773.shoppingwebappteam9.catalog;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Converts missing or inactive public items into an HTTP 404 response. */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ItemNotFoundException extends RuntimeException {
    public ItemNotFoundException(long id) {
        super("Item " + id + " was not found.");
    }
}
