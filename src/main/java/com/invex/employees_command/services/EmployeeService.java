package com.invex.employees_command.services;

import com.invex.employees_command.models.dto.EmployeeDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface EmployeeService {

    EmployeeDto create(EmployeeDto employeeDto);
    EmployeeDto getById(Long id);
    EmployeeDto update(Long id, EmployeeDto employeeDto);
    boolean deleteById(Long id);
    List<EmployeeDto> getAll();

}
