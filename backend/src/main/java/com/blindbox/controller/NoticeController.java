package com.blindbox.controller;

import com.blindbox.common.Result;
import com.blindbox.entity.Notice;
import com.blindbox.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 公告控制器
 * 处理公告的增删改查及前台展示
 */
@RestController
@RequestMapping("/api/notice")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    /**
     * 分页查询公告列表
     */
    @GetMapping("/page")
    public Result findAll(@RequestParam(defaultValue = "1") int pageNum,
                          @RequestParam(defaultValue = "10") int pageSize,
                          @RequestParam(required = false) String title) {
        try {
            return Result.success(noticeService.findAll(pageNum, pageSize, title));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID查询公告
     */
    @GetMapping("/{id}")
    public Result findById(@PathVariable Long id) {
        try {
            return Result.success(noticeService.findById(id));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 新增公告
     */
    @PostMapping
    public Result add(@RequestBody Notice notice) {
        try {
            noticeService.add(notice);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新公告
     */
    @PutMapping
    public Result update(@RequestBody Notice notice) {
        try {
            noticeService.update(notice);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据ID删除公告
     */
    @DeleteMapping("/{id}")
    public Result deleteById(@PathVariable Long id) {
        try {
            noticeService.deleteById(id);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 查询已发布的公告（前台展示用）
     */
    @GetMapping("/active")
    public Result findActive() {
        try {
            return Result.success(noticeService.findActive());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
