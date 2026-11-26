package org.example.aispingboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.example.aispingboot.DTO.command.EmotionDiaryCreateDTO;
import org.example.aispingboot.DTO.command.EmotionDiaryQueryDTO;
import org.example.aispingboot.DTO.response.EmotionDiaryAdminVO;
import org.example.aispingboot.DTO.response.EmotionStatVO;
import org.example.aispingboot.entity.EmotionDiary;
import org.example.aispingboot.exception.BusinessException;
import org.example.aispingboot.mapper.EmotionDiaryMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EmotionDiaryService {

    @Resource
    private EmotionDiaryMapper emotionDiaryMapper;

    public EmotionDiary create(Long userId, EmotionDiaryCreateDTO dto) {
        if (userId == null) {
            throw new BusinessException("用户未登录");
        }
        EmotionDiary diary = EmotionDiary.builder()
                .userId(userId)
                .diaryDate(dto.getDiaryDate())
                .moodScore(dto.getMoodScore())
                .dominantEmotion(dto.getDominantEmotion())
                .emotionTriggers(dto.getEmotionTriggers())
                .diaryContent(dto.getDiaryContent())
                .sleepQuality(dto.getSleepQuality())
                .stressLevel(dto.getStressLevel())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
        emotionDiaryMapper.insert(diary);
        return diary;
    }

    public Page<EmotionDiary> pageByUser(Long userId, EmotionDiaryQueryDTO query) {
        Page<EmotionDiary> page = new Page<>(normalizePageNum(query.getPageNum()), normalizePageSize(query.getPageSize()));

        LambdaQueryWrapper<EmotionDiary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EmotionDiary::getUserId, userId)
                .eq(query.getDominantEmotion() != null && !query.getDominantEmotion().isBlank(),
                        EmotionDiary::getDominantEmotion, query.getDominantEmotion())
                .ge(query.getStartDate() != null, EmotionDiary::getDiaryDate, query.getStartDate())
                .le(query.getEndDate() != null, EmotionDiary::getDiaryDate, query.getEndDate())
                .ge(query.getMinScore() != null, EmotionDiary::getMoodScore, query.getMinScore())
                .le(query.getMaxScore() != null, EmotionDiary::getMoodScore, query.getMaxScore())
                .like(query.getKeyword() != null && !query.getKeyword().isBlank(),
                        EmotionDiary::getDiaryContent, query.getKeyword())
                .orderByDesc(EmotionDiary::getDiaryDate)
                .orderByDesc(EmotionDiary::getId);

        return emotionDiaryMapper.selectPage(page, wrapper);
    }

    public IPage<EmotionDiaryAdminVO> adminPage(Long userId, EmotionDiaryQueryDTO query) {
        Page<EmotionDiaryAdminVO> page = new Page<>(normalizePageNum(query.getPageNum()), normalizePageSize(query.getPageSize()));
        return emotionDiaryMapper.selectAdminPage(page,
                userId,
                query.getDominantEmotion(),
                query.getKeyword(),
                query.getMinScore(),
                query.getMaxScore(),
                query.getStartDate(),
                query.getEndDate());
    }

    public void delete(Long id, Long userId) {
        EmotionDiary diary = emotionDiaryMapper.selectById(id);
        if (diary == null) {
            throw new BusinessException("情绪日记不存在");
        }
        if (userId != null && !userId.equals(diary.getUserId())) {
            throw new BusinessException("无权删除他人的情绪日记");
        }
        emotionDiaryMapper.deleteById(id);
    }

    public List<EmotionStatVO> stat(Long userId, EmotionDiaryQueryDTO query) {
        return emotionDiaryMapper.selectEmotionStat(userId, query.getStartDate(), query.getEndDate());
    }

    private long normalizePageNum(Integer pageNum) {
        return pageNum == null || pageNum < 1 ? 1L : pageNum;
    }

    private long normalizePageSize(Integer pageSize) {
        if (pageSize == null || pageSize < 1) {
            return 10L;
        }
        return Math.min(pageSize, 100);
    }
}
