package com.campus.express.controller;

import com.campus.express.common.Result;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/file")
public class FileUploadController {

    @Value("${app.file.tmp-dir:D:/毕设相关/项目/backend/tmp}")
    private String tmpDir;

    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        return uploadForUser(file, null, null);
    }

    @PostMapping("/upload/{userId}/{type}")
    public Result<String> uploadForUser(@RequestParam("file") MultipartFile file,
                                       @PathVariable(required = false) Long userId,
                                       @PathVariable(required = false) String type) {
        if (file == null || file.isEmpty()) {
            return Result.fail("文件不能为空");
        }
        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null) {
            return Result.fail("文件名无效");
        }
        String ext = "";
        int dotIndex = originalFilename.lastIndexOf('.');
        if (dotIndex > 0) {
            ext = originalFilename.substring(dotIndex);
        }

        // 按用户ID和类型组织文件路径
        String userDir = userId != null ? "user_" + userId : "temp";
        String newFileName;
        if (type != null && !type.isEmpty()) {
            newFileName = type + "_" + UUID.randomUUID().toString().replace("-", "") + ext;
        } else {
            newFileName = UUID.randomUUID().toString().replace("-", "") + ext;
        }

        File dir = new File(tmpDir, userDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File dest = new File(dir, newFileName);
        try {
            file.transferTo(dest);
        } catch (IOException e) {
            return Result.fail("文件保存失败: " + e.getMessage());
        }
        // 返回带用户目录的路径
        return Result.ok("/api/file/" + userDir + "/" + newFileName);
    }
}
