package org.service.reward_uploader.repository;

import org.junit.jupiter.api.Test;
import org.service.reward_uploader.dto.in.entity.Employee;
import org.service.reward_uploader.dto.in.entity.Reward;
import org.service.reward_uploader.repository.mapper.RewardRowMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class RewardRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;
    @Autowired
    private RewardRepository rewardRepository;

    @Autowired
    private RewardRowMapper rewardRowMapper;

    @Test
    void whenSaveReward_ThenGetCorrectCount() {
        Employee employee = new Employee("1", "John Doe");
        Reward reward1 = new Reward("1", "123", 1, LocalDateTime.now());
        Reward reward2 = new Reward("2", "123", 1, LocalDateTime.now());
        List<Reward> rewards = Arrays.asList(reward1, reward2);

        employeeRepository.insert(employee);
        rewardRepository.saveBatch(rewards);

        List<Reward> result = rewardRepository.findByEmployeeId("1");

        assertEquals(2, result.size());
    }

    @Test
    void whenNoRewardInDb_ThenReturnEmptyList() {
        List<Reward> result = rewardRepository.findByEmployeeId("8");

        assertTrue(result.isEmpty());
    }

    @Test
    void whenSaveRewardWithNullEmployeeId_ThenStillWorks() {
        Reward reward = new Reward("3", null, null, LocalDateTime.now());
        List<Reward> rewards = Arrays.asList(reward);


        assertThrows(DataIntegrityViolationException.class, () -> {
            rewardRepository.saveBatch(rewards);
        });
    }

}