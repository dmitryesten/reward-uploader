package org.service.reward_uploader.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.io.ByteArrayOutputStream;

import static org.service.reward_uploader.service.Constants.MAX_FILE_SIZE;
import static org.service.reward_uploader.service.file.parser.XlsxFileParserTest.getXlsxByteArrayOutputStream;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class FileUploadControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void whenValidCsvFile_ThenGetSuccessResponse() throws Exception {
        // Arrange
        MockMultipartFile validFile = new MockMultipartFile(
                "file",
                "valid.csv",
                "text/csv",
                "id,name,value\n1,John,100\n2,Jane,200".getBytes()
        );

        // Act & Assert
        mockMvc.perform(multipart("/api/t2/files/upload")
                        .file(validFile))
                .andExpect(status().isOk())
                .andExpect(content().string("A file is uploaded"));
    }

    @Test
    void whenValidXlsxFile_ThenGetSuccessResponse() throws Exception {
        // Создаём XLSX файл в памяти
        ByteArrayOutputStream outputStream = getXlsxByteArrayOutputStream();

        MockMultipartFile validFile = new MockMultipartFile(
                "file",
                "valid.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                outputStream.toByteArray()
        );


        mockMvc.perform(multipart("/api/t2/files/upload")
                        .file(validFile))
                .andExpect(status().isOk())
                .andExpect(content().string("A file is uploaded"));
    }

    @Test
    void whenUploadEmptyFile_ThenGet400ErrorAboutEmptyFile() throws Exception {
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file",
                "empty.csv",
                "text/csv",
                new byte[0]
        );

        mockMvc.perform(multipart("/api/t2/files/upload")
                        .file(emptyFile))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string("File file is empty"));
    }

    @Test
    void whenUploadInvalidFormat_ThenGet400Error() throws Exception {
        // Arrange
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file",
                "example.docx",
                "text/docx",
                new byte[1]
        );

        // Act & Assert
        mockMvc.perform(multipart("/api/t2/files/upload")
                        .file(emptyFile))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string("The docx is not supported for upload in the service. Valid formats must csv and xlsx."));
    }

    @Test
    void whenFileMore10MB_ThenGet400Error() throws Exception {
        // Arrange
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file",
                "example.docx",
                "text/docx",
                new byte[Math.toIntExact(MAX_FILE_SIZE + 10)]
        );

        // Act & Assert
        mockMvc.perform(multipart("/api/t2/files/upload")
                        .file(emptyFile))
                .andExpect(status().is4xxClientError())
                .andExpect(content().string("File size exceeds maximum allowed size of 10 MB"));
    }
}