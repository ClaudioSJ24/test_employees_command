package com.invex.employees_command.services;

import com.invex.employees_command.models.dto.EmployeeDto;
import com.invex.employees_command.models.entities.EmployeeEntity;
import com.invex.employees_command.models.mappers.Mappers;
import com.invex.employees_command.repositories.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }


    @Override
    @Transactional
    public EmployeeDto create(EmployeeDto employeeDto) {
        //return Mappers.toEmployeeDto(this.employeeRepository.saveAll()); Insertar muchos objetos
        return Mappers.toEmployeeDto(this.employeeRepository.save(Mappers.toEmployeeEntity(employeeDto)));

    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeDto getById(Long id) {

        return this.employeeRepository.findById(id).map(Mappers::toEmployeeDto).orElse(null);

    }

    @Override
    @Transactional
    public EmployeeDto update(Long id, EmployeeDto employeeDto) {

        Optional<EmployeeEntity> optionalEmployee = this.employeeRepository.findById(id);
        if (optionalEmployee.isPresent()){

            EmployeeEntity employeeEntity = optionalEmployee.orElse(null);
            employeeEntity.setFirstName(employeeDto.firstName());
            employeeEntity.setMiddleName(employeeDto.middleName());
            employeeEntity.setPaternalSurname(employeeDto.paternalSurname());
            employeeEntity.setMaternalSurname(employeeDto.maternalSurname());
            //employeeEntity.setAge(employeeDto.age());
            employeeEntity.setGender(employeeDto.gender());
            employeeEntity.setDateOfBirth(employeeDto.dateOfBirth());
            employeeEntity.setJobTitle(employeeDto.jobTitle());
            employeeEntity.setActive(employeeDto.active());

            return Mappers.toEmployeeDto(this.employeeRepository.save(employeeEntity));
        }

        return null;
    }

    @Override
    @Transactional
    public boolean deleteById(Long id) {

        boolean result = this.employeeRepository.existsById(id);
        if (result){

            this.employeeRepository.deleteById(id);
            return true;
        }
        return false;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDto> getAll() {
        return this.employeeRepository.findAll()
                .stream()
                .map(Mappers::toEmployeeDto)
                .toList();
    }
}
