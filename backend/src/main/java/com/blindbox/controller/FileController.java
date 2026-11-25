package com.blindbox.controller;

import com.blindbox.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * 文件上传控制器
 * 处理文件上传，使用UUID重命名防止冲突
 */
@RestController
@RequestMapping("/api/file")
public class FileController {

    /** 文件上传保存路径 */
    @Value("${file.upload.path}")
    private String uploadPath;

    /**
     * 上传文件
     */
    @PostMapping("/upload")
    public Result upload(@RequestParam MultipartFile file) {
        try {
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }
            String filename = UUID.randomUUID().toString() + extension;

            // 确保上传目录存在，按项目要求保存到D盘项目同名目录
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            file.transferTo(new File(uploadDir, filename));
            // 返回可访问的URL路径，前端通过/files代理访问
            return Result.success("/files/" + filename);
        } catch (IOException e) {
            return Result.error("文件上传失败：" + e.getMessage());
        }
    }
}
