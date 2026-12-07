package com.grading.exceptions;

public class WithdrawalDeadlinePassedException extends RuntimeException {

    public WithdrawalDeadlinePassedException(String message) {
        super(message);
    }
}
