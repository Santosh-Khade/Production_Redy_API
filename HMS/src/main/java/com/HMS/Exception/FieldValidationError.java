package com.HMS.Exception;


public record FieldValidationError(
        String field,
        String rejectedValue,
        String message
) {
}
