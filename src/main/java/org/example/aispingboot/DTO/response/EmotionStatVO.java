package org.example.aispingboot.DTO.response;

import lombok.Data;

@Data
public class EmotionStatVO {

    private String dominantEmotion;

    private Long diaryCount;

    private Double avgMoodScore;
}
