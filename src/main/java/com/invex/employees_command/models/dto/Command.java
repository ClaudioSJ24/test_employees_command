package com.invex.employees_command.models.dto;

import com.invex.employees_command.models.enums.CommandType;

public record Command<T>(
        CommandType type,
        Long id,
        T body
) {
}
