package org.example.aispingboot.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import jakarta.annotation.Resource;
import org.example.aispingboot.DTO.response.ConsultationMessageResponseDTO;
import org.example.aispingboot.DTO.response.ConsultationSessionVO;
import org.example.aispingboot.common.Result;
import org.example.aispingboot.exception.BusinessException;
import org.example.aispingboot.service.ConsultationMessageService;
import org.example.aispingboot.service.ConsultationSessionService;
import org.example.aispingboot.util.CurrentUserUtil;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/psychological-chat")
public class ConsultationSessionController {

    @Resource
    private ConsultationSessionService consultationSessionService;

    @Resource
    private ConsultationMessageService consultationMessageService;

    @GetMapping("/sessions")
    public Result<IPage<ConsultationSessionVO>> sessions(@RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
                                                         @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        Long userId = CurrentUserUtil.getUserId();
        if (CurrentUserUtil.isAdmin()) {
            return Result.ok(consultationSessionService.pageAll(pageNum, pageSize));
        }
        return Result.ok(consultationSessionService.pageByUser(userId, pageNum, pageSize));
    }

    @GetMapping("/sessions/{sessionId}/messages")
    public Result<List<ConsultationMessageResponseDTO>> messages(@PathVariable String sessionId) {
        return Result.ok(consultationMessageService.listBySession(parseSessionId(sessionId)));
    }

    @DeleteMapping("/sessions/{sessionId}")
    public Result<Void> delete(@PathVariable String sessionId) {
        Long userId = CurrentUserUtil.isAdmin() ? null : CurrentUserUtil.getUserId();
        consultationSessionService.deleteSession(userId, parseSessionId(sessionId));
        return Result.ok();
    }

    @GetMapping("/session/{sessionId}/emotion")
    public Result<Map<String, Object>> emotion(@PathVariable String sessionId) {
        return Result.ok(consultationSessionService.getEmotionSummary(parseSessionId(sessionId)));
    }

    private Long parseSessionId(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new BusinessException("会话ID不能为空");
        }
        String value = raw.startsWith("session_") ? raw.substring("session_".length()) : raw;
        try {
            return Long.valueOf(value);
        } catch (NumberFormatException e) {
            throw new BusinessException("会话ID格式错误");
        }
    }
}
