package org.service.reward_uploader.service.file;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.service.reward_uploader.dto.in.FileRecordDto;
import org.service.reward_uploader.exception.FileException;
import org.service.reward_uploader.service.Constants;
import org.service.reward_uploader.service.file.parser.IFileParser;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileUploadService {

    private final Map<String, IFileParser> parsers;

    public List<FileRecordDto>  uploadFile(MultipartFile file) {
        if (file.getOriginalFilename() == null ) {
            throw new FileException("File is invalid");
        }
        if (file.isEmpty()) {
            throw new FileException("File " + file.getName() + " is empty");
        }
        if (file.getSize() > Constants.MAX_FILE_SIZE) {
            throw new FileException("File size exceeds maximum allowed size of 10 MB");
        }

        var fileName = file.getOriginalFilename();
        var extension = getFileExtension(fileName);

        IFileParser parser = parsers.get(extension);

        return parser.parse(file);
    }

    protected String getFileExtension(String fileName) {
        var extension = fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
        return parsers.keySet().stream()
                .filter(key -> key.contains(extension))
                .findFirst()
                .orElseThrow(() -> new FileException("The " + extension + " is not supported for upload in the service. Valid formats must csv and xlsx."));
    }

}
