package org.example.aispingboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.aispingboot.DTO.response.EmotionDiaryAdminVO;
import org.example.aispingboot.DTO.response.EmotionStatVO;
import org.example.aispingboot.entity.EmotionDiary;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface EmotionDiaryMapper extends BaseMapper<EmotionDiary> {

    IPage<EmotionDiaryAdminVO> selectAdminPage(IPage<EmotionDiaryAdminVO> page,
                                               @Param("userId") Long userId,
                                               @Param("dominantEmotion") String dominantEmotion,
                                               @Param("keyword") String keyword,
                                               @Param("minScore") Integer minScore,
                                               @Param("maxScore") Integer maxScore,
                                               @Param("startDate") LocalDate startDate,
                                               @Param("endDate") LocalDate endDate);

    List<EmotionStatVO> selectEmotionStat(@Param("userId") Long userId,
                                          @Param("startDate") LocalDate startDate,
                                          @Param("endDate") LocalDate endDate);
}
