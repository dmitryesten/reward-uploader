package org.service.reward_uploader.repository;


import org.service.reward_uploader.dto.in.entity.Reward;
import org.service.reward_uploader.repository.mapper.RewardRowMapper;
import org.springframework.jdbc.core.namedparam.BeanPropertySqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class RewardRepository {

    private final static String SELECT_BY_EMPLOYEE_ID =
            "SELECT id, employee_id, name, received_date FROM reward WHERE employee_id = :employeeId ";
    private final static String INSERT_REWARD =
            "INSERT INTO reward (id, employee_id, name, received_date) VALUES (:id, :employeeId, :name, :receivedDate)";

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final RewardRowMapper rewardRowMapper;

    public RewardRepository(NamedParameterJdbcTemplate jdbcTemplate, RewardRowMapper rewardRowMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.rewardRowMapper = rewardRowMapper;
    }

    public List<Reward> findByEmployeeId(String employeeId) {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("employeeId", employeeId);
        return jdbcTemplate.query(SELECT_BY_EMPLOYEE_ID, parameters, rewardRowMapper);
    }

    public void saveBatch(List<Reward> rewards) {
        SqlParameterSource[] batch = rewards.stream()
                .map(BeanPropertySqlParameterSource::new)
                .toArray(SqlParameterSource[]::new);
        jdbcTemplate.batchUpdate(INSERT_REWARD, batch);
    }

}
