package com.invex.employees_command.models.dto;

import com.invex.employees_command.models.enums.Gender;

public record EmployeeDto(
        Long id,
        String firstName,
        String middleName,
        String paternalSurname,
        String maternalSurname,
        Integer age,
        Gender gender,
        String dateOfBirth,
        String jobTitle,
        Boolean active
) {
}
