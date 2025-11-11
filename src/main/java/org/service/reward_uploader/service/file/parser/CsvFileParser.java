package org.service.reward_uploader.service.file.parser;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;
import org.service.reward_uploader.dto.in.FileRecordDto;
import org.service.reward_uploader.exception.FileException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import static org.service.reward_uploader.service.Constants.HeaderFile.*;

@Slf4j
@Service
public class CsvFileParser implements IFileParser {

    @Override
    public List<FileRecordDto> parse(MultipartFile input) {
        List<FileRecordDto> records = new ArrayList<>();
        try (var reader = new InputStreamReader(input.getInputStream())) {
            CSVFormat format = CSVFormat.DEFAULT
                    .builder()
                    .setHeader(ID_EMPL, FULL_NAME_EMPL, ID_REWARD, NAME_REWARD, RECEIVED_DATE)
                    .setSkipHeaderRecord(true)
                    .setIgnoreEmptyLines(true)
                    .setTrim(true)
                    .build();

            Iterable<CSVRecord> csvRecords = format.parse(reader);

            for (CSVRecord record : csvRecords) {
                records.add(mapToDto(record));
            }
        } catch (IOException e) {
            throw new FileException("Error of parsing CSV file", e);
        }
        return records;
    }

    private FileRecordDto mapToDto(CSVRecord record) {
        return FileRecordDto.builder()
                .id(getValueSafely(record, ID_EMPL))
                .name(getValueSafely(record, FULL_NAME_EMPL))
                .idReward(getValueSafely(record, ID_REWARD))
                .nameReward(getValueSafely(record, NAME_REWARD))
                .createdTime(parseDateTime(getValueSafely(record, RECEIVED_DATE)))
                .build();
    }

    private String getValueSafely(CSVRecord record, String headerName) {
        try {
            String value = record.get(headerName);
            return (value != null && !value.trim().isEmpty()) ? value.trim() : null;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private LocalDateTime parseDateTime(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDateTime.parse(dateStr);
        } catch (Exception e) {
            throw new DateTimeParseException("Invalid format created_time = {}", dateStr, 0);
        }
    }

}
