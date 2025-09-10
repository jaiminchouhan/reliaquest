package com.reliaquest.api;

import com.reliaquest.api.model.CreateEmployeeInput;
import com.reliaquest.api.model.Employee;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiApplicationTest {

    @LocalServerPort
    private int port;

    @Autowired
    public TestRestTemplate restTemplate;

    private String url(String path) {
        return "http://localhost:" + port + path;
    }

    private final static UUID ID1 = UUID.randomUUID();
    private final static Employee employee1 = new Employee(ID1, "Alice", 1000, 25, "Engineer", "alice@test.com");

    @Test
    void createGetAndDeleteAnEmployeeSuccessfully() {

        final ResponseEntity<Employee> getResponse = restTemplate.getForEntity(url("/api/v1/employee/" + employee1.getId()), Employee.class);

        assertEquals(HttpStatus.NOT_FOUND, getResponse.getStatusCode());

        final CreateEmployeeInput input = new CreateEmployeeInput(employee1.getName(),
                employee1.getSalary(), employee1.getAge(), employee1.getTitle());

        final ResponseEntity<Employee> postResponse = restTemplate.postForEntity(url("/api/v1/employee"), input, Employee.class);

        assertEquals(HttpStatus.CREATED, postResponse.getStatusCode());
        assertThat(postResponse.hasBody());
        assertEquals(employee1.getName(), postResponse.getBody().getName());
        assertEquals(employee1.getSalary(), postResponse.getBody().getSalary());
        assertEquals(employee1.getAge(), postResponse.getBody().getAge());
        assertEquals(employee1.getTitle(), postResponse.getBody().getTitle());

        final ResponseEntity<String> deleteResponse = restTemplate.exchange(
                url("/api/v1/employee/" + postResponse.getBody().getId()),
                HttpMethod.DELETE,
                null,
                String.class
        );

        assertThat(deleteResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(deleteResponse.hasBody());
        assertThat(deleteResponse.getBody()).isEqualTo(employee1.getName());
    }
}
