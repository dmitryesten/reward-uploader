package org.service.reward_uploader.service.file.parser;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.service.reward_uploader.dto.in.FileRecordDto;
import org.service.reward_uploader.exception.FileException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import static org.service.reward_uploader.service.Constants.ISO_FORMATTER;

@Slf4j
@Service
public class XlsxFileParser implements IFileParser {

    @Override
    public List<FileRecordDto> parse(MultipartFile input) {
        List<FileRecordDto> records = new ArrayList<>();
        try (Workbook workbook = new XSSFWorkbook(input.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            Iterator<Row> rowIterator = sheet.iterator();

            rowIterator.next(); // Пропустить заголовки

            while (rowIterator.hasNext()) {
                Row row = rowIterator.next();
                records.add(mapToDto(row));
            }
        } catch (IOException e) {
            throw new FileException("Error of parsing XLSX file", e);
        }
        return records;
    }

    private FileRecordDto mapToDto(Row row) {
        return FileRecordDto.builder()
                .id(getStringValue(row.getCell(0)))
                .name(getStringValue(row.getCell(1)))
                .idReward(getStringValue(row.getCell(2)))
                .nameReward(getStringValue(row.getCell(3)))
                .createdTime(getLocalDateTimeValue(row.getCell(4)))
                .build();
    }

    private String getStringValue(Cell cell) {
        if (cell == null) return StringUtils.EMPTY;
        return switch (cell.getCellType()) {
            case STRING -> cell.getStringCellValue();
            case NUMERIC -> String.valueOf((long) cell.getNumericCellValue());
            default -> StringUtils.EMPTY;
        };
    }

    private LocalDateTime getLocalDateTimeValue(Cell cell) {
        if (cell == null) return null;

        return switch (cell.getCellType()) {
            case STRING -> {
                String dateStr = cell.getStringCellValue();
                if (dateStr == null || dateStr.isEmpty()) {
                    yield null;
                }
                try {
                    yield LocalDateTime.parse(dateStr, ISO_FORMATTER);
                } catch (Exception e) {
                    yield null;
                }
            }
            case NUMERIC -> {
                if (DateUtil.isCellDateFormatted(cell)) {
                    yield cell.getLocalDateTimeCellValue();
                } else {
                    yield null;
                }
            }
            default -> null;
        };
    }
}
