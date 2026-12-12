package com.company.orderaggregator.exception;

import lombok.Getter;
import org.springframework.http.HttpStatusCode;


@Getter
public class DownstreamServiceException extends RuntimeException {
    private final HttpStatusCode statusCode;

    public DownstreamServiceException(HttpStatusCode statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }
}
