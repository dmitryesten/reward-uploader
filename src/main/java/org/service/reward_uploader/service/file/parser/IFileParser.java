package org.service.reward_uploader.service.file.parser;

import org.service.reward_uploader.dto.in.FileRecordDto;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;

public interface IFileParser {

    List<FileRecordDto> parse(MultipartFile input);

}
