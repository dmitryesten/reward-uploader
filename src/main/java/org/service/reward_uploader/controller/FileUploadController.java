package org.service.reward_uploader.controller;

import lombok.extern.slf4j.Slf4j;
import org.service.reward_uploader.dto.in.FileRecordDto;
import org.service.reward_uploader.service.RecordProcessService;
import org.service.reward_uploader.service.file.FileUploadService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.stream.Collectors;


@Slf4j
@RestController
@RequestMapping("/api/t2")
public class FileUploadController {

    private final FileUploadService fileService;
    private final RecordProcessService recordService;

    public FileUploadController(
            FileUploadService fileService,
            RecordProcessService recordService) {
        this.fileService = fileService;
        this.recordService = recordService;
    }

    @PostMapping("/files/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) {
        log.info("Start to upload a file ....");
        fileService.uploadFile(file).stream()
                .collect(Collectors.groupingBy(FileRecordDto::id))
                .forEach(recordService::save);
        return ResponseEntity.ok("A file is uploaded");
    }

}
