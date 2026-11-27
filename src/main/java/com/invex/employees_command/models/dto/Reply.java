package com.invex.employees_command.models.dto;

import com.invex.employees_command.models.enums.ReplyStatus;

public record Reply<T>(
        ReplyStatus status,
        String message,
        T body
) {
}
