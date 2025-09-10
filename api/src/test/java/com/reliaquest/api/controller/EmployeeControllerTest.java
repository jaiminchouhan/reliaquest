package com.reliaquest.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.reliaquest.api.model.CreateEmployeeInput;
import com.reliaquest.api.model.DeleteEmployeeInput;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.service.EmployeeService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static java.util.Collections.emptyList;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockBean
    EmployeeService employeeService;

    private final static UUID ID1 = UUID.randomUUID();
    private final static UUID ID2 = UUID.randomUUID();
    private final static UUID ID3 = UUID.randomUUID();

    private final static Employee employee1 = new Employee(ID1, "Alice", 1000, 25, "Engineer", "alice@test.com");
    private final static Employee employee2 = new Employee(ID2, "Bob", 2000, 30, "Manager", "bob@test.com");
    private final static Employee employee3 = new Employee(ID3, "Alec", 1500, 31, "Manager", "alec@test.com");

    @Test
    void getAllEmployeesReturnsListOfEmployeesCorrectlyWhenEmployeesPresent() throws Exception {

        when(employeeService.getAllEmployees()).thenReturn(List.of(employee1, employee2));

        mockMvc.perform(get("/api/v1/employee"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(objectMapper.writeValueAsString(List.of(employee1, employee2))));
    }

    @Test
    void getAllEmployeesReturnsEmptyListWhenNoEmployeesFound() throws Exception {

        when(employeeService.getAllEmployees()).thenReturn(emptyList());

        mockMvc.perform(get("/api/v1/employee"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(objectMapper.writeValueAsString(emptyList())));
    }

    @Test
    void getEmployeesByNameSearchReturnsFilteredEmployeesWhenNamePartiallyMatches() throws Exception {
        when(employeeService.getAllEmployees()).thenReturn(List.of(employee1, employee2, employee3));

        mockMvc.perform(get("/api/v1/employee/search/Al"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(objectMapper.writeValueAsString(List.of(employee1, employee3))));
    }

    @Test
    void getEmployeesByNameSearchReturnsEmptyListWhenNoEmployeesWithNameSearchTermFound() throws Exception {
        when(employeeService.getAllEmployees()).thenReturn(List.of(employee1, employee2, employee3));

        mockMvc.perform(get("/api/v1/employee/search/udsfjjdsfgnf"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(objectMapper.writeValueAsString(emptyList())));
    }

    @Test
    void getEmployeeByIdReturnsEmployeeWhenEmployeeWithMatchingIdFound() throws Exception {

        when(employeeService.getEmployee(ID1.toString())).thenReturn(employee1);

        mockMvc.perform(get("/api/v1/employee/" + ID1.toString()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(objectMapper.writeValueAsString(employee1)));
    }

    @Test
    void getEmployeeByIdReturnsNotFoundWhenEmployeeIdNotFound() throws Exception {
        when(employeeService.getEmployee("99")).thenReturn(null);

        mockMvc.perform(get("/api/v1/employee/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getHighestSalaryOfEmployeesReturnsMaxSalaryOfAllEmployees() throws Exception {

        when(employeeService.getAllEmployees()).thenReturn(List.of(employee1, employee2, employee3));

        mockMvc.perform(get("/api/v1/employee/highestSalary"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().string("2000"));
    }

    @Test
    void getHighestSalaryOfEmployeesReturnsZeroIfEmployeeListIsEmpty() throws Exception {

        when(employeeService.getAllEmployees()).thenReturn(emptyList());

        mockMvc.perform(get("/api/v1/employee/highestSalary"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().string("0"));
    }

    @Test
    void getTopTenHighestEarningEmployeeNamesReturnsListOfTopTenNamesSortedBySalaryDescending() throws Exception {
        when(employeeService.getAllEmployees()).thenReturn(List.of(employee1, employee2, employee3));

        mockMvc.perform(get("/api/v1/employee/topTenHighestEarningEmployeeNames"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(objectMapper.writeValueAsString(List.of("Bob", "Alec", "Alice"))));
    }

    @Test
    void getTopTenHighestEarningEmployeeNamesReturnsEmptyListIfNoEmployeesFound() throws Exception {
        when(employeeService.getAllEmployees()).thenReturn(emptyList());

        mockMvc.perform(get("/api/v1/employee/topTenHighestEarningEmployeeNames"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(objectMapper.writeValueAsString(emptyList())));
    }

    @Test
    void createEmployeeReturnsEmployeeWhenCreatedSuccessfully() throws Exception {

        final CreateEmployeeInput input = new CreateEmployeeInput(employee1.getName(),
                employee1.getSalary(), employee1.getAge(), employee1.getTitle());

        when(employeeService.createEmployee(any())).thenReturn(employee1);

        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json(objectMapper.writeValueAsString(employee1)));
    }

    @Test
    void createEmployeeReturnsBadRequestWhenEmployeeNotCreatedSuccessfully() throws Exception {

        when(employeeService.createEmployee(any())).thenReturn(null);

        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(employee1)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteEmployeeByIdReturnsNameOfDeletedEmployeeWhenDeletedSuccessfully() throws Exception {

        when(employeeService.getEmployee("1")).thenReturn(employee1);
        when(employeeService.deleteEmployee(any(DeleteEmployeeInput.class)))
                .thenReturn("Alice");

        mockMvc.perform(delete("/api/v1/employee/1"))
                .andExpect(status().isOk())
                .andExpect(content().string("Alice"));
    }

    @Test
    void deleteEmployeeByIdReturnsNotFoundWhenEmployeeToDeleteNotFound() throws Exception {
        when(employeeService.getEmployee("99")).thenReturn(null);

        mockMvc.perform(delete("/api/v1/employee/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteEmployeeByIdReturnsBadRequestWhenEmployeeNotDeletedSuccessfully() throws Exception {

        when(employeeService.getEmployee("1")).thenReturn(employee1);
        when(employeeService.deleteEmployee(any(DeleteEmployeeInput.class))).thenReturn(null);

        mockMvc.perform(delete("/api/v1/employee/1"))
                .andExpect(status().isBadRequest());
    }
}
