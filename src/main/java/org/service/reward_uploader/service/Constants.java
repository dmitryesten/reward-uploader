package org.service.reward_uploader.service;

import lombok.experimental.UtilityClass;

import java.time.format.DateTimeFormatter;

@UtilityClass
public class Constants {

    public static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    public static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10 MB в байтах

    public static class HeaderFile {
        public static final String ID_EMPL = "id сотрудника";
        public static final String FULL_NAME_EMPL = "ФИО сотрудника";
        public static final String ID_REWARD = "id награды";
        public static final String NAME_REWARD = "название награды";
        public static final String RECEIVED_DATE = "дата получения";
    }

}
