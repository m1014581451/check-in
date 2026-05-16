package org.example.checkin.model.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 字典实体
 */
@Data
@TableName("sys_dict")
public class Dict {
    @TableId
    private Long id;
    private String type;      // 字典类型，例如 "user_status"
    private String value;     // 字典值，例如 "1"
    private String label;     // 字典标签，例如 "正常"
    private Integer sort;     // 排序
    private LocalDateTime deletedAt; // 软删除标识
}