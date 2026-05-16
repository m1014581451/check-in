package org.example.checkin.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传 Service
 */
public interface FileUploadService {

    /**
     * 上传图片到 COS
     * @param file 图片文件
     * @param folder 文件夹路径（如：project-cover）
     * @return 图片访问 URL
     */
    String uploadImage(MultipartFile file, String folder);

    /**
     * 删除 COS 中的文件
     * @param fileUrl 文件 URL
     */
    void deleteFile(String fileUrl);
}
