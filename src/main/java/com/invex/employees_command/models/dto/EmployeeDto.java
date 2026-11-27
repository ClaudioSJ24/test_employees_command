package com.invex.employees_command.models.dto;

import com.invex.employees_command.models.enums.Gender;

public record EmployeeDto(
        Long id,
        String firstName,
        String middleName,       // optional
        String paternalSurname,
        String maternalSurname,  // optional
        //Integer age,
        Gender gender,
        String dateOfBirth,      // dd-MM-yyyy
        String jobTitle,
        //Instant entryDate,       // automatic when null
        Boolean active
) {
}
