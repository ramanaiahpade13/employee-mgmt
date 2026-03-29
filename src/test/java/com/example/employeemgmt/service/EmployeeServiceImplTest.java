package com.example.employeemgmt.service;

import com.example.employeemgmt.dto.EmployeeRequest;
import com.example.employeemgmt.dto.EmployeeResponse;
import com.example.employeemgmt.exception.DuplicateResourceException;
import com.example.employeemgmt.exception.ResourceNotFoundException;
import com.example.employeemgmt.model.Employee;
import com.example.employeemgmt.repository.EmployeeRepository;
import com.example.employeemgmt.service.impl.EmployeeServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private EmployeeRequest employeeRequest;
    private Employee employee;

    @BeforeEach
    void setUp() {
        employeeRequest = EmployeeRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .department("Engineering")
                .salary(new BigDecimal("50000"))
                .build();

        employee = Employee.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .department("Engineering")
                .salary(new BigDecimal("50000"))
                .build();
    }

    // ===== CREATE EMPLOYEE TESTS =====

    @Test
    void should_CreateEmployee_When_ValidRequest() {
        when(employeeRepository.existsByEmail(anyString())).thenReturn(false);
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);

        EmployeeResponse response = employeeService.createEmployee(employeeRequest);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getFirstName()).isEqualTo("John");
        assertThat(response.getLastName()).isEqualTo("Doe");
        assertThat(response.getEmail()).isEqualTo("john.doe@example.com");
        assertThat(response.getDepartment()).isEqualTo("Engineering");
        assertThat(response.getSalary()).isEqualByComparingTo(new BigDecimal("50000"));
        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    void should_ThrowDuplicateResourceException_When_EmailAlreadyExists() {
        when(employeeRepository.existsByEmail("john.doe@example.com")).thenReturn(true);

        assertThatThrownBy(() -> employeeService.createEmployee(employeeRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("john.doe@example.com");

        verify(employeeRepository, never()).save(any(Employee.class));
    }

    // ===== GET EMPLOYEE BY ID TESTS =====

    @Test
    void should_ReturnEmployee_When_ValidId() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        EmployeeResponse response = employeeService.getEmployeeById(1L);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getEmail()).isEqualTo("john.doe@example.com");
    }

    @Test
    void should_ThrowResourceNotFoundException_When_EmployeeIdNotFound() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.getEmployeeById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    // ===== GET ALL EMPLOYEES TESTS =====

    @Test
    void should_ReturnEmployeeList_When_EmployeesExist() {
        Employee employee2 = Employee.builder()
                .id(2L)
                .firstName("Jane")
                .lastName("Smith")
                .email("jane.smith@example.com")
                .department("HR")
                .salary(new BigDecimal("60000"))
                .build();

        when(employeeRepository.findAll()).thenReturn(List.of(employee, employee2));

        List<EmployeeResponse> responses = employeeService.getAllEmployees();

        assertThat(responses).hasSize(2);
        assertThat(responses.get(0).getFirstName()).isEqualTo("John");
        assertThat(responses.get(1).getFirstName()).isEqualTo("Jane");
    }

    @Test
    void should_ReturnEmptyList_When_NoEmployeesExist() {
        when(employeeRepository.findAll()).thenReturn(Collections.emptyList());

        List<EmployeeResponse> responses = employeeService.getAllEmployees();

        assertThat(responses).isEmpty();
    }

    // ===== UPDATE EMPLOYEE TESTS =====

    @Test
    void should_UpdateEmployee_When_ValidIdAndRequest() {
        EmployeeRequest updateRequest = EmployeeRequest.builder()
                .firstName("John")
                .lastName("Updated")
                .email("john.doe@example.com")
                .department("Management")
                .salary(new BigDecimal("75000"))
                .build();

        Employee updatedEmployee = Employee.builder()
                .id(1L)
                .firstName("John")
                .lastName("Updated")
                .email("john.doe@example.com")
                .department("Management")
                .salary(new BigDecimal("75000"))
                .build();

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(any(Employee.class))).thenReturn(updatedEmployee);

        EmployeeResponse response = employeeService.updateEmployee(1L, updateRequest);

        assertThat(response.getLastName()).isEqualTo("Updated");
        assertThat(response.getDepartment()).isEqualTo("Management");
        assertThat(response.getSalary()).isEqualByComparingTo(new BigDecimal("75000"));
        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    void should_ThrowResourceNotFoundException_When_UpdatingNonExistentEmployee() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.updateEmployee(99L, employeeRequest))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");

        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void should_ThrowDuplicateResourceException_When_UpdatingWithExistingEmail() {
        EmployeeRequest updateRequest = EmployeeRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("existing@example.com")
                .department("Engineering")
                .salary(new BigDecimal("50000"))
                .build();

        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeRepository.existsByEmail("existing@example.com")).thenReturn(true);

        assertThatThrownBy(() -> employeeService.updateEmployee(1L, updateRequest))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("existing@example.com");

        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void should_AllowUpdate_When_EmailUnchanged() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(any(Employee.class))).thenReturn(employee);

        EmployeeResponse response = employeeService.updateEmployee(1L, employeeRequest);

        assertThat(response).isNotNull();
        assertThat(response.getEmail()).isEqualTo("john.doe@example.com");
        verify(employeeRepository).save(any(Employee.class));
        verify(employeeRepository, never()).existsByEmail(anyString());
    }

    // ===== DELETE EMPLOYEE TESTS =====

    @Test
    void should_DeleteEmployee_When_ValidId() {
        when(employeeRepository.findById(1L)).thenReturn(Optional.of(employee));

        employeeService.deleteEmployee(1L);

        verify(employeeRepository).delete(employee);
    }

    @Test
    void should_ThrowResourceNotFoundException_When_DeletingNonExistentEmployee() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.deleteEmployee(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");

        verify(employeeRepository, never()).delete(any(Employee.class));
    }
}
