package org.service.reward_uploader.service.file.parser;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.service.reward_uploader.dto.in.FileRecordDto;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CsvFileParserTest {

    private final CsvFileParser csvFileParser = new CsvFileParser();

    @Test
    void whenParseCsv_ShouldReturnListRecordDto() {
        String csvContent = """
            id сотрудника,ФИО сотрудника,id награды,название награды,дата получения
            1,Иванов Иван Иванович,101,Награда 1,2025-11-09T10:30:00
            2,Петров Петр Петрович,102,Награда 2,2025-11-09T11:00:00
            """;

        MockMultipartFile file = new MockMultipartFile(
                "test.csv",
                "test.csv",
                "text/csv",
                csvContent.getBytes()
        );


        List<FileRecordDto> result = csvFileParser.parse(file);

        // Проверки
        assertEquals(2, result.size(), "Должно быть 2 записи");

        FileRecordDto firstRecord = result.get(0);
        assertEquals("1", firstRecord.id());
        assertEquals("Иванов Иван Иванович", firstRecord.name());
        assertEquals("101", firstRecord.idReward());
        assertEquals("Награда 1", firstRecord.nameReward());
        assertEquals(LocalDateTime.parse("2025-11-09T10:30:00"), firstRecord.createdTime());

        FileRecordDto secondRecord = result.get(1);
        assertEquals("2", secondRecord.id());
        assertEquals("Петров Петр Петрович", secondRecord.name());
        assertEquals("102", secondRecord.idReward());
        assertEquals("Награда 2", secondRecord.nameReward());
        assertEquals(LocalDateTime.parse("2025-11-09T11:00:00"), secondRecord.createdTime());
    }

    @ParameterizedTest
    @MethodSource("provideValidCsvData")
    void whenParserValidCases_ShouldReturnListDto(String csvContent, int expectedCount) throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "test.csv",
                "test.csv",
                "text/csv",
                csvContent.getBytes()
        );

        List<FileRecordDto> result = csvFileParser.parse(file);

        assertEquals(expectedCount, result.size(), "Количество записей должно совпадать");
    }

    static Stream<Arguments> provideValidCsvData() {
        return Stream.of(
                Arguments.of("""
                    id сотрудника,ФИО сотрудника,id награды,название награды,дата получения
                    """, 0),
                Arguments.of("""
                    id сотрудника,ФИО сотрудника,id награды,название награды,дата получения
                    1,Иванов Иван
                    2,Петров Петр Петрович,102,Награда 2,2025-11-09T11:00:00
                    """, 2),
                Arguments.of("""
                    id сотрудника,ФИО сотрудника,id награды,название награды,дата получения
                    1,Иванов Иван Иванович,101,Награда 1,2025-11-09T12:00:00
                    1,Иванов Иван Иванович,102,,2025-11-09T11:00:00
                    3,Сидоров Сидор Сидорович,103,Награда 3,2025-11-09T12:00:00
                    """, 3)
        );
    }

}