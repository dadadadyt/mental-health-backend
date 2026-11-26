package org.example.aispingboot.DTO.command;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
public class EmotionDiaryQueryDTO {

    private Integer pageNum = 1;

    private Integer pageSize = 10;

    private String dominantEmotion;

    private String keyword;

    private Integer minScore;

    private Integer maxScore;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;
}
