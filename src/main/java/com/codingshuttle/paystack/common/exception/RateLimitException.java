package com.codingshuttle.paystack.common.exception;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RateLimitException extends RuntimeException {

    public final int retryAfterSeconds;
    public final int remaining;

    public RateLimitException(String message, int retryAfterSeconds) {
        super(message);
        this.retryAfterSeconds = retryAfterSeconds;
        this.remaining = 0;
    }

}
