package com.invex.employees_command.repositories;

import com.invex.employees_command.models.dto.EmployeeDto;
import com.invex.employees_command.models.entities.EmployeeEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<EmployeeEntity, Long> {
}
