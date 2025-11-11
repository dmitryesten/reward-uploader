package org.service.reward_uploader.service.process;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.service.reward_uploader.dto.in.FileRecordDto;
import org.service.reward_uploader.dto.in.entity.Employee;
import org.service.reward_uploader.dto.in.entity.Reward;
import org.service.reward_uploader.repository.EmployeeRepository;
import org.service.reward_uploader.repository.RewardRepository;
import org.service.reward_uploader.service.RecordProcessService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecordProcessServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private RewardRepository rewardRepository;
    @InjectMocks
    private RecordProcessService recordProcessService;

    @Captor
    private ArgumentCaptor<List<Reward>> rewardListCaptor;
    @Captor
    private ArgumentCaptor<Employee> employeeCaptor;


    @Test
    void processRecords_ShouldSaveEmployeesAndRewards() {
        List<FileRecordDto> records = recordsTest() ;

        // Мокаем existsById для возврата true (сотрудник существует)
        when(employeeRepository.existsById("1")).thenReturn(true);
        when(employeeRepository.existsById("2")).thenReturn(true);

        // Вызов метода
        recordProcessService.processRecords(records);

        // Проверка, что для 2 сотрудников был вызван 2 раза insert
        verify(employeeRepository, times(2)).insert(employeeCaptor.capture());
        verify(rewardRepository, times(2)).saveBatch(rewardListCaptor.capture());

        List<Employee> savedEmployees = employeeCaptor.getAllValues();
        List<List<Reward>> savedRewards = rewardListCaptor.getAllValues();

        assertEquals(2, savedEmployees.size());
        assertEquals(2, savedRewards.size());

        // Проверка первого сотрудника
        Employee firstEmployee = savedEmployees.get(0);
        assertNotNull(firstEmployee.id());
        assertEquals("1", firstEmployee.id());
        // Проверка награды первого сотрудинка
        List<Reward> firstRewards = savedRewards.get(0);
        assertEquals(2, firstRewards.size());
    }

    @Test
    @DisplayName("Проверяем что если сотрудника нет в бд, то не выполнять insert")
    void processRecords_WithNonExistentEmployee_ShouldNotSaveRewards() {
        FileRecordDto record = new FileRecordDto("111", "Неизвестный", "101", "Награда", LocalDateTime.now());
        List<FileRecordDto> records = List.of(record);

        when(employeeRepository.existsById("111")).thenReturn(false);

        recordProcessService.processRecords(records);

        // методы insert не вызваны для не существующего сотрудника
        verify(employeeRepository, never()).insert(any(Employee.class));
        verify(rewardRepository, never()).saveBatch(any());
    }

    @Test
    @DisplayName("Проверяем группировку по id сотрудника")
    void groupByIdEmployee_ShouldGroupRecordsCorrectly() {
        List<FileRecordDto> records = recordsTest();

        Map<String, List<FileRecordDto>> result = recordProcessService.groupByIdEmployee(records);

        assertEquals(2, result.size());
        assertEquals(2, result.get("1").size());
        assertEquals(1, result.get("2").size());
    }

    private List<FileRecordDto> recordsTest() {
        var record1 = new FileRecordDto("1", "Иванов", "101", "Награда 1", LocalDateTime.now());
        var record2 = new FileRecordDto("1", "Иванов", "102", "Награда 2", LocalDateTime.now());
        var record3 = new FileRecordDto("2", "Петров", "103", "Награда 3", LocalDateTime.now());

        return List.of(record1, record2, record3);
    }
}