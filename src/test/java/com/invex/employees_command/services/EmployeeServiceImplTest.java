package com.invex.employees_command.services;

import com.invex.employees_command.models.dto.EmployeeDto;
import com.invex.employees_command.models.entities.EmployeeEntity;
import com.invex.employees_command.models.enums.Gender;
import com.invex.employees_command.models.mappers.Mappers;
import com.invex.employees_command.repositories.EmployeeRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    private static final Long ID = 1L;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private EmployeeEntity entity;

    @Mock
    private EmployeeDto dto;

    @InjectMocks
    private EmployeeServiceImpl service;

    private MockedStatic<Mappers> mappers;

    @BeforeEach
    void setUp() {
        mappers = mockStatic(Mappers.class);
    }

    @AfterEach
    void tearDown() {
        mappers.close();
    }


    @Test
    @DisplayName("create: guarda la entidad y devuelve el DTO")
    void createSavesAndReturnsDto() {
        EmployeeEntity savedEntity = mock(EmployeeEntity.class);
        EmployeeDto savedDto = mock(EmployeeDto.class);
        mappers.when(() -> Mappers.toEmployeeEntity(dto)).thenReturn(entity);
        mappers.when(() -> Mappers.toEmployeeDto(savedEntity)).thenReturn(savedDto);
        when(employeeRepository.save(entity)).thenReturn(savedEntity);

        EmployeeDto result = service.create(dto);

        assertSame(savedDto, result);
        verify(employeeRepository).save(entity);
    }

    @Test
    @DisplayName("getById: devuelve el DTO cuando el empleado existe")
    void getByIdReturnsDtoWhenFound() {
        when(employeeRepository.findById(ID)).thenReturn(Optional.of(entity));
        mappers.when(() -> Mappers.toEmployeeDto(entity)).thenReturn(dto);

        EmployeeDto result = service.getById(ID);

        assertSame(dto, result);
        verify(employeeRepository).findById(ID);
    }

    @Test
    @DisplayName("getById: devuelve null cuando no existe")
    void getByIdReturnsNullWhenNotFound() {
        when(employeeRepository.findById(ID)).thenReturn(Optional.empty());

        assertNull(service.getById(ID));
        mappers.verifyNoInteractions();
    }

    @Test
    @DisplayName("update: actualiza los campos, guarda y devuelve el DTO")
    void updateModifiesAndSavesWhenFound() {
        EmployeeDto updatedDto = mock(EmployeeDto.class);
        when(dto.firstName()).thenReturn("Ana");
        when(dto.middleName()).thenReturn("María");
        when(dto.paternalSurname()).thenReturn("López");
        when(dto.maternalSurname()).thenReturn("Pérez");
        when(employeeRepository.findById(ID)).thenReturn(Optional.of(entity));
        when(employeeRepository.save(entity)).thenReturn(entity);
        mappers.when(() -> Mappers.toEmployeeDto(entity)).thenReturn(updatedDto);

        EmployeeDto result = service.update(ID, dto);

        assertSame(updatedDto, result);
        verify(entity).setFirstName("Ana");
        verify(entity).setMiddleName("María");
        verify(entity).setPaternalSurname("López");
        verify(entity).setMaternalSurname("Pérez");

        var age = dto.age();
        var gender = dto.gender();
        var dateOfBirth = dto.dateOfBirth();
        var jobTitle = dto.jobTitle();
        var active = dto.active();
        verify(entity).setAge(age);
        verify(entity).setGender(gender);
        verify(entity).setDateOfBirth(dateOfBirth);
        verify(entity).setJobTitle(jobTitle);
        verify(entity).setActive(active);

        verify(employeeRepository).save(entity);
    }

    @Test
    @DisplayName("update: devuelve null y no guarda cuando no existe")
    void updateReturnsNullWhenNotFound() {
        when(employeeRepository.findById(ID)).thenReturn(Optional.empty());

        assertNull(service.update(ID, dto));
        verify(employeeRepository, never()).save(any());
        mappers.verifyNoInteractions();
    }

    @Test
    @DisplayName("deleteById: elimina y devuelve true cuando existe")
    void deleteByIdReturnsTrueWhenExists() {
        when(employeeRepository.existsById(ID)).thenReturn(true);

        assertTrue(service.deleteById(ID));
        verify(employeeRepository).deleteById(ID);
    }

    @Test
    @DisplayName("deleteById: devuelve false y no elimina cuando no existe")
    void deleteByIdReturnsFalseWhenNotExists() {
        when(employeeRepository.existsById(ID)).thenReturn(false);

        assertFalse(service.deleteById(ID));
        verify(employeeRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("getAll: devuelve los DTOs en el mismo orden")
    void getAllReturnsMappedList() {
        EmployeeEntity secondEntity = mock(EmployeeEntity.class);
        EmployeeDto secondDto = mock(EmployeeDto.class);
        when(employeeRepository.findAll()).thenReturn(List.of(entity, secondEntity));
        mappers.when(() -> Mappers.toEmployeeDto(entity)).thenReturn(dto);
        mappers.when(() -> Mappers.toEmployeeDto(secondEntity)).thenReturn(secondDto);

        List<EmployeeDto> result = service.getAll();

        assertEquals(List.of(dto, secondDto), result);
    }

    @Test
    @DisplayName("getAll: devuelve una lista vacía cuando no hay empleados")
    void getAllReturnsEmptyList() {
        when(employeeRepository.findAll()).thenReturn(List.of());

        assertTrue(service.getAll().isEmpty());
        mappers.verifyNoInteractions();
    }


}