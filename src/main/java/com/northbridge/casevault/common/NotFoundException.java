package com.northbridge.casevault.common;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

//throws this when a record doesn't exist or the user is not allowed to see it, both become a 404.
@ResponseStatus(HttpStatus.NOT_FOUND)
public class NotFoundException extends RuntimeException {
}