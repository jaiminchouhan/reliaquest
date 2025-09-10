package com.reliaquest.api.service;

import com.reliaquest.api.model.DeleteEmployeeInput;
import com.reliaquest.api.model.Employee;
import com.reliaquest.api.model.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class EmployeeService {

    private final RestTemplate restTemplate = new RestTemplate();

    private static final String BASE_URL = "http://localhost:8112/api/v1/employee";

    private static final Logger log = LoggerFactory.getLogger(EmployeeService.class);

    public List<Employee> getAllEmployees() {

        log.info("Retrieving all employees");

        final ResponseEntity<Response<List<Employee>>> response = restTemplate.exchange(
                BASE_URL,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<Response<List<Employee>>>() {
                }
        );

        return response.getBody() != null ? response.getBody().data() : List.of();
    }

    public Employee getEmployee(final String uuid) {

        log.info("Retrieving one employee with id '{}'", uuid);

        try {
            ResponseEntity<Response<Employee>> response = restTemplate.exchange(
                    BASE_URL + "/" + uuid,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<Response<Employee>>() {
                    }
            );

            return response.getBody() != null ? response.getBody().data() : null;
        } catch (HttpClientErrorException.NotFound ex) {
            return null;
        }
    }


    public Employee createEmployee(final Object input) {

        log.info("Creating one employee");

        final HttpEntity<Object> request = new HttpEntity<>(input);

        final ResponseEntity<Response<Employee>> response = restTemplate.exchange(
                BASE_URL,
                HttpMethod.POST,
                request,
                new ParameterizedTypeReference<Response<Employee>>() {
                }
        );

        return response.getBody() != null ? response.getBody().data() : null;
    }

    public String deleteEmployee(final Object input) {

        log.info("Deleting one employee");

        final HttpEntity<Object> request = new HttpEntity<>(input);

        final ResponseEntity<Response<Boolean>> response = restTemplate.exchange(
                BASE_URL,
                HttpMethod.DELETE,
                request,
                new ParameterizedTypeReference<Response<Boolean>>() {
                }
        );

        final Boolean deleted = response.getBody() != null ? response.getBody().data() : Boolean.FALSE;
        return deleted ? ((DeleteEmployeeInput) input).getName() : null;
    }
}
