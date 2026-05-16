package org.example.checkin.service.impl;

import com.qcloud.cos.COSClient;
import com.qcloud.cos.model.ObjectMetadata;
import com.qcloud.cos.model.PutObjectRequest;
import org.example.checkin.common.exception.BusinessException;
import org.example.checkin.config.CosConfig;
import org.example.checkin.service.FileUploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.UUID;

/**
 * 文件上传 Service 实现
 */
@Service
public class FileUploadServiceImpl implements FileUploadService {

    @Autowired
    private COSClient cosClient;

    @Autowired
    private CosConfig cosConfig;

    /**
     * 上传图片到 COS
     */
    @Override
    public String uploadImage(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("文件不能为空");
        }

        // 验证文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new BusinessException("只支持图片文件");
        }

        // 验证文件大小（限制 5MB）
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new BusinessException("图片大小不能超过 5MB");
        }

        try {
            // 生成文件名
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".")
                    ? originalFilename.substring(originalFilename.lastIndexOf("."))
                    : ".jpg";
            String fileName = UUID.randomUUID().toString().replace("-", "") + extension;

            // 构建 COS 对象键（文件路径）
            String key = folder + "/" + fileName;

            // 设置元数据
            ObjectMetadata metadata = new ObjectMetadata();
            metadata.setContentLength(file.getSize());
            metadata.setContentType(contentType);

            // 上传文件
            InputStream inputStream = file.getInputStream();
            PutObjectRequest putObjectRequest = new PutObjectRequest(
                    cosConfig.getBucket(),
                    key,
                    inputStream,
                    metadata
            );
            cosClient.putObject(putObjectRequest);

            // 关闭流
            inputStream.close();

            // 返回访问 URL
            return cosConfig.getDomain() + "/" + key;

        } catch (Exception e) {
            throw new BusinessException("图片上传失败：" + e.getMessage());
        }
    }

    /**
     * 删除 COS 中的文件
     */
    @Override
    public void deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return;
        }

        try {
            // 从 URL 中提取文件键
            String domain = cosConfig.getDomain();
            if (fileUrl.startsWith(domain)) {
                String key = fileUrl.substring(domain.length() + 1);
                cosClient.deleteObject(cosConfig.getBucket(), key);
            }
        } catch (Exception e) {
            // 删除失败不抛异常，避免影响主流程
            System.err.println("删除文件失败: " + e.getMessage());
        }
    }
}
