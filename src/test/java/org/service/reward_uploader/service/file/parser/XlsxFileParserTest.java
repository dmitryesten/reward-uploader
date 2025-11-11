package org.service.reward_uploader.service.file.parser;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jetbrains.annotations.NotNull;
import org.junit.jupiter.api.Test;
import org.service.reward_uploader.dto.in.FileRecordDto;
import org.springframework.mock.web.MockMultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class XlsxFileParserTest {

    private final XlsxFileParser xlsxFileParser = new XlsxFileParser();

    @Test
    void parse_ShouldReturnCorrectFileRecordDtos_WhenValidXlsxFile() throws IOException {
        // Создаём XLSX файл в памяти
        ByteArrayOutputStream outputStream = getXlsxByteArrayOutputStream();

        MockMultipartFile file = new MockMultipartFile(
                "test.xlsx",
                "test.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                outputStream.toByteArray()
        );

        // Вызов метода
        List<FileRecordDto> result = xlsxFileParser.parse(file);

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

    public static ByteArrayOutputStream getXlsxByteArrayOutputStream() throws IOException {
        XSSFWorkbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("TestSheet");

        // Подготовка тестовых данных
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("id сотрудника");
        headerRow.createCell(1).setCellValue("ФИО сотрудника");
        headerRow.createCell(2).setCellValue("id награды");
        headerRow.createCell(3).setCellValue("название награды");
        headerRow.createCell(4).setCellValue("дата получения");

        Row dataRow1 = sheet.createRow(1);
        dataRow1.createCell(0).setCellValue("1");
        dataRow1.createCell(1).setCellValue("Иванов Иван Иванович");
        dataRow1.createCell(2).setCellValue("101");
        dataRow1.createCell(3).setCellValue("Награда 1");
        dataRow1.createCell(4).setCellValue("2025-11-09T10:30:00");
        Row dataRow2 = sheet.createRow(2);
        dataRow2.createCell(0).setCellValue("2");
        dataRow2.createCell(1).setCellValue("Петров Петр Петрович");
        dataRow2.createCell(2).setCellValue("102");
        dataRow2.createCell(3).setCellValue("Награда 2");
        dataRow2.createCell(4).setCellValue("2025-11-09T11:00:00");

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();
        return outputStream;
    }

}