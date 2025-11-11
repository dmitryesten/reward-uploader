package org.service.reward_uploader.repository.mapper;

import org.service.reward_uploader.dto.in.entity.Reward;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

@Component
public class RewardRowMapper implements RowMapper<Reward> {

    @Override
    public Reward mapRow(ResultSet rs, int rowNum) throws SQLException {
        return new Reward(
                rs.getString("id"),
                rs.getString("name"),
                rs.getInt("employee_id"),
                rs.getObject("received_date", LocalDateTime.class)
        );
    }

}
