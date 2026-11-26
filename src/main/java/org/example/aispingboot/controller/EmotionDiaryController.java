package org.example.aispingboot.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.example.aispingboot.DTO.command.EmotionDiaryCreateDTO;
import org.example.aispingboot.DTO.command.EmotionDiaryQueryDTO;
import org.example.aispingboot.DTO.response.EmotionDiaryAdminVO;
import org.example.aispingboot.DTO.response.EmotionStatVO;
import org.example.aispingboot.common.Result;
import org.example.aispingboot.entity.EmotionDiary;
import org.example.aispingboot.service.EmotionDiaryService;
import org.example.aispingboot.util.CurrentUserUtil;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/emotion-diary")
public class EmotionDiaryController {

    @Resource
    private EmotionDiaryService emotionDiaryService;

    @PostMapping
    public Result<EmotionDiary> add(@Valid @RequestBody EmotionDiaryCreateDTO createDTO) {
        return Result.ok(emotionDiaryService.create(CurrentUserUtil.getUserId(), createDTO));
    }

    @GetMapping("/page")
    public Result<Page<EmotionDiary>> page(EmotionDiaryQueryDTO query) {
        return Result.ok(emotionDiaryService.pageByUser(CurrentUserUtil.getUserId(), query));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        emotionDiaryService.delete(id, CurrentUserUtil.getUserId());
        return Result.ok();
    }

    @GetMapping("/stat")
    public Result<List<EmotionStatVO>> stat(EmotionDiaryQueryDTO query) {
        return Result.ok(emotionDiaryService.stat(CurrentUserUtil.getUserId(), query));
    }

    @GetMapping("/admin/page")
    public Result<IPage<EmotionDiaryAdminVO>> adminPage(EmotionDiaryQueryDTO query,
                                                        @RequestParam(value = "userId", required = false) Long userId) {
        if (!CurrentUserUtil.isAdmin()) {
            return Result.error();
        }
        return Result.ok(emotionDiaryService.adminPage(userId, query));
    }

    @DeleteMapping("/admin/{id}")
    public Result<Void> adminDelete(@PathVariable Long id) {
        if (!CurrentUserUtil.isAdmin()) {
            return Result.error();
        }
        emotionDiaryService.delete(id, null);
        return Result.ok();
    }
}
