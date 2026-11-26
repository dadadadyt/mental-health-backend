package org.example.aispingboot.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.example.aispingboot.DTO.command.ConsultationSessionCreateDTO;
import org.example.aispingboot.DTO.response.ConsultationSessionVO;
import org.example.aispingboot.entity.ConsultationMessage;
import org.example.aispingboot.entity.ConsultationSession;
import org.example.aispingboot.entity.User;
import org.example.aispingboot.exception.BusinessException;
import org.example.aispingboot.mapper.ConsultationMessageMapper;
import org.example.aispingboot.mapper.ConsultationSessionMapper;
import org.example.aispingboot.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class ConsultationSessionService {
    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ConsultationSessionMapper consultationSessionMapper;

    @Autowired
    private ConsultationMessageMapper consultationMessageMapper;

    public IPage<ConsultationSessionVO> pageByUser(Long userId, Integer pageNum, Integer pageSize) {
        Page<ConsultationSessionVO> page = new Page<>(normalizePageNum(pageNum), normalizePageSize(pageSize));
        return consultationSessionMapper.selectSessionPage(page, userId);
    }

    public IPage<ConsultationSessionVO> pageAll(Integer pageNum, Integer pageSize) {
        Page<ConsultationSessionVO> page = new Page<>(normalizePageNum(pageNum), normalizePageSize(pageSize));
        return consultationSessionMapper.selectSessionPage(page, null);
    }

    public Map<String, Object> getEmotionSummary(Long sessionId) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("primaryEmotion", "中性");
        result.put("emotionScore", 50);
        result.put("isNegative", false);
        result.put("riskLevel", 0);
        result.put("suggestion", "情绪状态平稳");
        result.put("improvementSuggestions", new ArrayList<>());

        ConsultationSession session = consultationSessionMapper.selectById(sessionId);
        if (session != null && StrUtil.isNotBlank(session.getLastEmotionAnalysis())) {
            try {
                JSONObject analysis = JSONUtil.parseObj(session.getLastEmotionAnalysis());
                result.putAll(analysis);
            } catch (Exception ignored) {
            }
        }
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    public void deleteSession(Long userId, Long sessionId) {
        ConsultationSession session = consultationSessionMapper.selectById(sessionId);
        if (session == null) {
            throw new BusinessException("会话不存在");
        }
        if (userId != null && !userId.equals(session.getUserId())) {
            throw new BusinessException("无权删除他人的会话");
        }
        LambdaQueryWrapper<ConsultationMessage> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ConsultationMessage::getSessionId, sessionId);
        consultationMessageMapper.delete(wrapper);
        consultationSessionMapper.deleteById(sessionId);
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

    public ConsultationSession createSession(Long userId, ConsultationSessionCreateDTO createDTO) {
        // 验证用户是否存在
        User user =userMapper.selectById(userId);
        if (user != null) {
            // 创建会话记录
             ConsultationSession session = ConsultationSession.builder()
                    .userId(userId)
                    .sessionTitle(createDTO.getSessionTitle())
                    .startedAt(LocalDateTime.now())
                    .build();
            // 如果未提供标题
            if (StrUtil.isBlank(createDTO.getSessionTitle())) {
                session.setSessionTitle(String.format("宁渡AI助手 - " + DateUtil.format(LocalDateTime.now(), "MM-dd HH:mm")));
            }

            // 插入记录
            consultationSessionMapper.insert(session);
            return session;
        }

        return null;
    }
}
