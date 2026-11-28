package com.invex.employees_command.models.mappers;

import com.invex.employees_command.models.entities.EmployeeEntity;
import com.invex.employees_command.models.dto.EmployeeDto;

public final class Mappers {

    static public EmployeeDto toEmployeeDto(EmployeeEntity employeeEntity){
        return new EmployeeDto(
                employeeEntity.getId(),
                employeeEntity.getFirstName(),
                employeeEntity.getMiddleName(),
                employeeEntity.getPaternalSurname(),
                employeeEntity.getMaternalSurname(),
               // employeeEntity.getAge(),
                employeeEntity.getGender(),
                employeeEntity.getDateOfBirth(),
                employeeEntity.getJobTitle(),
                employeeEntity.getActive()
        );
    }

    static public EmployeeEntity toEmployeeEntity(EmployeeDto employeeDto){

        EmployeeEntity entity = new EmployeeEntity(
                employeeDto.firstName(),
                employeeDto.middleName(),
                employeeDto.paternalSurname(),
                employeeDto.maternalSurname(),
                employeeDto.gender(),
                employeeDto.dateOfBirth(),
                employeeDto.jobTitle(),
                employeeDto.active()

        );

        entity.setId(employeeDto.id());

        return entity;


    }
}
