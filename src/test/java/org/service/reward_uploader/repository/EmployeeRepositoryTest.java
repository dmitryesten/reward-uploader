package org.service.reward_uploader.repository;

import org.junit.jupiter.api.Test;
import org.service.reward_uploader.dto.in.entity.Employee;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertTrue;


@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    @Test
    void whenSaveNewEmp_ThenExistInDb() {
        Employee employee = new Employee("123", "John Doe");

        employeeRepository.insert(employee);

        assertTrue(employeeRepository.existsById("123"));
    }

}