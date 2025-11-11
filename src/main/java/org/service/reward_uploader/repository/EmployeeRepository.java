package org.service.reward_uploader.repository;

import org.service.reward_uploader.dto.in.entity.Employee;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;


@Repository
public class EmployeeRepository {

    private final static String EXISTS_EMPLOYEE = "SELECT EXISTS(SELECT 1 FROM employee WHERE id = :id) ";
    private final static String INSERT_EMPLOYEE = "INSERT INTO employee (id, full_name) VALUES (:id, :fullName) ";

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public EmployeeRepository(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Boolean existsById(String id) {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("id", id);
        return jdbcTemplate.queryForObject(EXISTS_EMPLOYEE, parameters, Boolean.class);
    }

    public void insert(Employee employee) {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("id", employee.id());
        parameters.put("fullName", employee.name());
        jdbcTemplate.update(INSERT_EMPLOYEE, parameters);
    }

}
