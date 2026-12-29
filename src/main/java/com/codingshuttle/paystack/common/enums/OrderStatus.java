package com.codingshuttle.paystack.common.enums;

public enum OrderStatus {
    CREATED,
    ATTEMPTED,
    PAID,
    CANCELED;

    /**
     * Can either be CREATED or ATTEMPTED
     * */
    public boolean isPayable() {
        return this == CREATED || this == ATTEMPTED;
    }
}
