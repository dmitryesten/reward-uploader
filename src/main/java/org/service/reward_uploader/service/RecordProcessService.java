package org.service.reward_uploader.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.service.reward_uploader.dto.in.FileRecordDto;
import org.service.reward_uploader.dto.in.entity.Employee;
import org.service.reward_uploader.dto.in.entity.Reward;
import org.service.reward_uploader.repository.EmployeeRepository;
import org.service.reward_uploader.repository.RewardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RecordProcessService {

    private final EmployeeRepository employeeRepository;
    private final RewardRepository rewardRepository;

    public RecordProcessService(EmployeeRepository employeeRepository, RewardRepository rewardRepository) {
        this.employeeRepository = employeeRepository;
        this.rewardRepository = rewardRepository;
    }

    public void processRecords(List<FileRecordDto> records) {
        var groupedRecord = groupByIdEmployee(records);
        groupedRecord.forEach(this::save);
    }

    @Transactional
    public void save(String employeeId, List<FileRecordDto> reward) {
        var notExistsEmployee = !employeeRepository.existsById(employeeId);
        if (notExistsEmployee) {
            log.info("There is not the employee with id = {}, his rewards will not save", employeeId);
            return;
        }

        var employee = getEmployee(employeeId, reward);
        var rewards = getRewards(employeeId, reward);

        employeeRepository.insert(employee);
        if (!CollectionUtils.isEmpty(rewards)) {
            rewardRepository.saveBatch(rewards);
        }
        log.info("The employee with id = {} and his rewards were successfully saved.", employeeId);
    }

    public Map<String, List<FileRecordDto>> groupByIdEmployee(List<FileRecordDto> records) {
        return records.stream().collect(Collectors.groupingBy(FileRecordDto::id));
    }

    private static List<Reward> getRewards(String employeeId, List<FileRecordDto> reward) {
        return reward.stream()
            .map(record ->
                Reward.builder()
                        .id(record.id())
                        .employeeId(Integer.getInteger(employeeId))
                        .name(record.name())
                        .receivedDate(record.createdTime())
                        .build()).toList();
    }

    private static Employee getEmployee(String employeeId, List<FileRecordDto> reward) {
        return Employee.builder()
                .id(employeeId)
                .name(getNameEmployee(reward))
                .build();
    }

    private static String getNameEmployee(List<FileRecordDto> reward) {
        return reward.stream().map(FileRecordDto::name)
                .filter(StringUtils::isNotEmpty)
                .findFirst().orElse(null);
    }

}
