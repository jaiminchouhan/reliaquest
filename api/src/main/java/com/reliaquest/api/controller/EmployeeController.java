package com.reliaquest.api.controller;

import com.reliaquest.api.model.DeleteEmployeeInput;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/employee")
@RequiredArgsConstructor
public class EmployeeController implements IEmployeeController {

    private final EmployeeService employeeService;

    private static final Logger log = LoggerFactory.getLogger(EmployeeController.class);

    @Override
    @GetMapping
    public ResponseEntity<List<Employee>> getAllEmployees() {

        final List allEmployees = employeeService.getAllEmployees();

        log.info("Successfully retrieved all employees matching");

        return ResponseEntity.ok(allEmployees);
    }

    @Override
    @GetMapping("/search/{searchString}")
    public ResponseEntity<List<Employee>> getEmployeesByNameSearch(final @PathVariable String searchString) {
        final List<Employee> filteredEmployeeList = employeeService.getAllEmployees().stream()
                .filter(e -> e.getName().toLowerCase().contains(searchString.toLowerCase()))
                .collect(Collectors.toList());

        log.info("Successfully retrieved {} employees matching search string '{}'",
                filteredEmployeeList.size(), searchString);

        return ResponseEntity.ok(filteredEmployeeList);
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<Employee> getEmployeeById(final @PathVariable String id) {
        final Employee foundEmployee = employeeService.getEmployee(id);

        if (foundEmployee == null) {
            log.warn("No employee found with id '{}'", id);
            return ResponseEntity.notFound().build();
        }

        log.info("Successfully retrieved employee with id '{}'", id);
        return ResponseEntity.ok(foundEmployee);
    }

    @Override
    @GetMapping("/highestSalary")
    public ResponseEntity<Integer> getHighestSalaryOfEmployees() {
        final Integer highestSalary = employeeService.getAllEmployees().stream()
                .map(e -> e.getSalary())
                .max((i, i2) -> i.compareTo(i2))
                .orElse(0);

        log.info("Successfully retrieved the highest salary value");

        return ResponseEntity.ok(highestSalary);
    }

    @Override
    @GetMapping("/topTenHighestEarningEmployeeNames")
    public ResponseEntity<List<String>> getTopTenHighestEarningEmployeeNames() {
        List<String> top10Employees = employeeService.getAllEmployees().stream()
                .sorted(Comparator.comparingInt(Employee::getSalary).reversed())
                .map(e -> e.getName())
                .limit(10)
                .toList();

        log.info("Successfully retrieved list of highest earning employee names");

        return ResponseEntity.ok(top10Employees);
    }

    @Override
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEmployeeById(final @PathVariable String id) {
        final Employee employeeToDelete = employeeService.getEmployee(id);

        if (employeeToDelete == null) {
            log.error("No employee found with id '{}'", id);

            return ResponseEntity.notFound().build();
        }

        final String employeeToDeleteName = employeeToDelete.getName();
        final String employeeNameDeleted = employeeService.deleteEmployee(new DeleteEmployeeInput(employeeToDeleteName));

        if (employeeNameDeleted == null) {
            log.error("Employee with id '{}' not deleted successfully", id);

            return ResponseEntity.badRequest().build();
        }
        log.warn("Employee with id '{}' deleted successfully", id);

        return ResponseEntity.ok(employeeToDeleteName);
    }

    @Override
    @PostMapping
    public ResponseEntity<Employee> createEmployee(final @RequestBody Object employeeInput) {

        final Employee createdEmployee = employeeService.createEmployee(employeeInput);

        if (createdEmployee == null) {
            log.error("Employee not created successfully");

            return ResponseEntity.badRequest().build();
        }

        log.warn("Employee with name '{}' deleted successfully", createdEmployee.getName());

        return ResponseEntity.status(HttpStatus.CREATED).body(createdEmployee);
    }
}
