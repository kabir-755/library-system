package com.example.library.exception;

public class MemberLimitExceededException extends LibraryException {
    public MemberLimitExceededException(String memberName, int limit) {
        super(memberName + " has reached the limit of " + limit + " books.");
    }
}
