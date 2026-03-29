package com.example.employeemgmt.controller;

import com.example.employeemgmt.dto.EmployeeRequest;
import com.example.employeemgmt.dto.EmployeeResponse;
import com.example.employeemgmt.exception.DuplicateResourceException;
import com.example.employeemgmt.exception.GlobalExceptionHandler;
import com.example.employeemgmt.exception.ResourceNotFoundException;
import com.example.employeemgmt.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EmployeeService employeeService;

    @Autowired
    private ObjectMapper objectMapper;

    private EmployeeResponse createSampleResponse() {
        return EmployeeResponse.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .department("Engineering")
                .salary(new BigDecimal("50000"))
                .build();
    }

    private EmployeeRequest createSampleRequest() {
        return EmployeeRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .department("Engineering")
                .salary(new BigDecimal("50000"))
                .build();
    }

    // ===== CREATE EMPLOYEE TESTS =====

    @Test
    void should_ReturnCreated_When_ValidCreateRequest() throws Exception {
        EmployeeResponse response = createSampleResponse();
        when(employeeService.createEmployee(any(EmployeeRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createSampleRequest())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.firstName", is("John")))
                .andExpect(jsonPath("$.lastName", is("Doe")))
                .andExpect(jsonPath("$.email", is("john.doe@example.com")))
                .andExpect(jsonPath("$.department", is("Engineering")))
                .andExpect(jsonPath("$.salary", is(50000)));
    }

    @Test
    void should_ReturnBadRequest_When_FirstNameIsBlank() throws Exception {
        EmployeeRequest request = createSampleRequest();
        request.setFirstName("");

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status", is(400)))
                .andExpect(jsonPath("$.errors.firstName").exists());
    }

    @Test
    void should_ReturnBadRequest_When_LastNameIsBlank() throws Exception {
        EmployeeRequest request = createSampleRequest();
        request.setLastName("");

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.lastName").exists());
    }

    @Test
    void should_ReturnBadRequest_When_EmailIsInvalid() throws Exception {
        EmployeeRequest request = createSampleRequest();
        request.setEmail("invalid-email");

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    void should_ReturnBadRequest_When_EmailIsBlank() throws Exception {
        EmployeeRequest request = createSampleRequest();
        request.setEmail("");

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    void should_ReturnBadRequest_When_DepartmentIsBlank() throws Exception {
        EmployeeRequest request = createSampleRequest();
        request.setDepartment("");

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.department").exists());
    }

    @Test
    void should_ReturnBadRequest_When_SalaryIsNull() throws Exception {
        EmployeeRequest request = createSampleRequest();
        request.setSalary(null);

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.salary").exists());
    }

    @Test
    void should_ReturnBadRequest_When_SalaryIsNegative() throws Exception {
        EmployeeRequest request = createSampleRequest();
        request.setSalary(new BigDecimal("-1"));

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.salary").exists());
    }

    @Test
    void should_ReturnConflict_When_DuplicateEmail() throws Exception {
        when(employeeService.createEmployee(any(EmployeeRequest.class)))
                .thenThrow(new DuplicateResourceException("Employee with email john.doe@example.com already exists"));

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createSampleRequest())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)))
                .andExpect(jsonPath("$.message").value("Employee with email john.doe@example.com already exists"));
    }

    @Test
    void should_ReturnBadRequest_When_AllFieldsMissing() throws Exception {
        EmployeeRequest request = new EmployeeRequest();

        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isMap());
    }

    // ===== GET EMPLOYEE BY ID TESTS =====

    @Test
    void should_ReturnEmployee_When_ValidId() throws Exception {
        EmployeeResponse response = createSampleResponse();
        when(employeeService.getEmployeeById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/employees/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(1)))
                .andExpect(jsonPath("$.firstName", is("John")))
                .andExpect(jsonPath("$.email", is("john.doe@example.com")));
    }

    @Test
    void should_ReturnNotFound_When_EmployeeIdDoesNotExist() throws Exception {
        when(employeeService.getEmployeeById(99L))
                .thenThrow(new ResourceNotFoundException("Employee not found with id: 99"));

        mockMvc.perform(get("/api/employees/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)))
                .andExpect(jsonPath("$.message").value("Employee not found with id: 99"));
    }

    // ===== GET ALL EMPLOYEES TESTS =====

    @Test
    void should_ReturnEmployeeList_When_EmployeesExist() throws Exception {
        EmployeeResponse response1 = createSampleResponse();
        EmployeeResponse response2 = EmployeeResponse.builder()
                .id(2L)
                .firstName("Jane")
                .lastName("Smith")
                .email("jane.smith@example.com")
                .department("HR")
                .salary(new BigDecimal("60000"))
                .build();

        when(employeeService.getAllEmployees()).thenReturn(List.of(response1, response2));

        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].firstName", is("John")))
                .andExpect(jsonPath("$[1].firstName", is("Jane")));
    }

    @Test
    void should_ReturnEmptyList_When_NoEmployeesExist() throws Exception {
        when(employeeService.getAllEmployees()).thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    // ===== UPDATE EMPLOYEE TESTS =====

    @Test
    void should_ReturnUpdatedEmployee_When_ValidUpdateRequest() throws Exception {
        EmployeeResponse updatedResponse = EmployeeResponse.builder()
                .id(1L)
                .firstName("John")
                .lastName("Updated")
                .email("john.doe@example.com")
                .department("Management")
                .salary(new BigDecimal("75000"))
                .build();

        when(employeeService.updateEmployee(eq(1L), any(EmployeeRequest.class))).thenReturn(updatedResponse);

        EmployeeRequest updateRequest = createSampleRequest();
        updateRequest.setLastName("Updated");
        updateRequest.setDepartment("Management");
        updateRequest.setSalary(new BigDecimal("75000"));

        mockMvc.perform(put("/api/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lastName", is("Updated")))
                .andExpect(jsonPath("$.department", is("Management")))
                .andExpect(jsonPath("$.salary", is(75000)));
    }

    @Test
    void should_ReturnNotFound_When_UpdatingNonExistentEmployee() throws Exception {
        when(employeeService.updateEmployee(eq(99L), any(EmployeeRequest.class)))
                .thenThrow(new ResourceNotFoundException("Employee not found with id: 99"));

        mockMvc.perform(put("/api/employees/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createSampleRequest())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }

    @Test
    void should_ReturnBadRequest_When_UpdateWithInvalidData() throws Exception {
        EmployeeRequest request = createSampleRequest();
        request.setEmail("invalid-email");

        mockMvc.perform(put("/api/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    void should_ReturnConflict_When_UpdatingWithDuplicateEmail() throws Exception {
        when(employeeService.updateEmployee(eq(1L), any(EmployeeRequest.class)))
                .thenThrow(new DuplicateResourceException("Employee with email existing@example.com already exists"));

        EmployeeRequest request = createSampleRequest();
        request.setEmail("existing@example.com");

        mockMvc.perform(put("/api/employees/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status", is(409)));
    }

    // ===== DELETE EMPLOYEE TESTS =====

    @Test
    void should_ReturnNoContent_When_DeletingExistingEmployee() throws Exception {
        doNothing().when(employeeService).deleteEmployee(1L);

        mockMvc.perform(delete("/api/employees/1"))
                .andExpect(status().isNoContent());

        verify(employeeService).deleteEmployee(1L);
    }

    @Test
    void should_ReturnNotFound_When_DeletingNonExistentEmployee() throws Exception {
        doThrow(new ResourceNotFoundException("Employee not found with id: 99"))
                .when(employeeService).deleteEmployee(99L);

        mockMvc.perform(delete("/api/employees/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }
}
