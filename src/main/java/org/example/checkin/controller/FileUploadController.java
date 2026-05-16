package org.example.checkin.controller;


import org.example.checkin.common.result.Result;
import org.example.checkin.service.CheckinProjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传控制器
 */
@RestController
@RequestMapping("/api/checkin/upload")
public class FileUploadController {

    @Autowired
    private CheckinProjectService checkinProjectService;

    /**
     * 上传项目封面图片
     * POST /api/checkin/upload/cover
     */
    @PostMapping("/cover")
    public Result<String> uploadCoverImage(@RequestParam("file") MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                return Result.error(400, "请选择要上传的图片");
            }

            String imageUrl = checkinProjectService.uploadCoverImage(file);
            return Result.success(imageUrl);

        } catch (IllegalArgumentException e) {
            return Result.error(400, e.getMessage());
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        } catch (Exception e) {
            return Result.error(500, "图片上传失败：" + e.getMessage());
        }
    }
}

