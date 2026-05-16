package org.example.checkin.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 用户表实体类
 * 对应数据库表：user
 * @author 打卡小程序
 */
@Data // Lombok注解：自动生成getter/setter/toString/equals/hashCode等方法
@TableName("user") // MyBatis-Plus注解：指定对应的数据库表名
public class User {

    // ==================== 基础字段（含校验） ====================
    /**
     * 用户主键ID
     */
    @TableId(type = IdType.AUTO) // 主键自增（匹配SQL中的AUTO_INCREMENT）
    private Long id;

    /**
     * 微信openid（唯一索引）
     */
    @Length(max = 100, message = "openid长度不能超过100个字符")
    private String openid;

    /**
     * 用户唯一标识（外部使用）
     */
    @Length(max = 36, message = "UUID长度不能超过36个字符")
    private String uuid;

    /**
     * 登录用户名
     */
    @NotBlank(message = "登录用户名不能为空")
    @Length(min = 4, max = 50, message = "用户名长度必须在4-50个字符之间")
    private String username;

    /**
     * 手机号
     */
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /**
     * 邮箱
     */
    @Email(message = "邮箱格式不正确")
    @Length(max = 100, message = "邮箱长度不能超过100个字符")
    private String email;

    /**
     * 密码（bcrypt加密，固定60字符）
     */
    @NotBlank(message = "密码不能为空")
    @Length(min = 60, max = 60, message = "密码长度必须为60个字符（bcrypt加密后）")
    @JsonIgnore // 序列化时隐藏密码，避免泄露
    private String password;

    /**
     * 用户昵称
     */
    @Length(max = 50, message = "昵称长度不能超过50个字符")
    private String nickname;

    /**
     * 头像URL
     */
    @Length(max = 255, message = "头像URL长度不能超过255个字符")
    private String avatar;

    /**
     * 性别：0-未知，1-男，2-女
     */
    @Min(value = 0, message = "性别只能是0（未知）、1（男）、2（女）")
    @Max(value = 2, message = "性别只能是0（未知）、1（男）、2（女）")
    private Integer gender;

    /**
     * 生日（修正：数据库是DATE类型，对应LocalDate而非LocalDateTime）
     */
    private LocalDate birthday;

    /**
     * 账号状态：0-禁用，1-正常，2-锁定
     */
    @NotNull(message = "账号状态不能为空")
    @Min(value = 0, message = "账号状态只能是0（禁用）、1（正常）、2（锁定）")
    @Max(value = 2, message = "账号状态只能是0（禁用）、1（正常）、2（锁定）")
    private Integer status;

    /**
     * 软删除：null-未删除，非null-删除时间
     */
    @JsonIgnore // 前端无需感知软删除字段
    private LocalDateTime deletedAt;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT) // 插入时自动填充
    @JsonIgnore // 前端只看格式化后的值
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE) // 插入/更新时自动填充
    @JsonIgnore // 前端无需关注
    private LocalDateTime updateTime;

    /**
     * 最后登录时间
     */
    private LocalDateTime lastLoginTime;

    // ==================== 枚举增强（提升业务可读性） ====================
    /**
     * 性别枚举
     */
    public enum GenderEnum {
        UNKNOWN(0, "未知"),
        MALE(1, "男"),
        FEMALE(2, "女");

        private final Integer code;
        private final String desc;

        GenderEnum(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }

        public Integer getCode() {
            return code;
        }

        public String getDesc() {
            return desc;
        }

        // 新增：通过code快速获取枚举
        public static GenderEnum getByCode(Integer code) {
            if (code == null) {
                return UNKNOWN;
            }
            for (GenderEnum e : values()) {
                if (e.code.equals(code)) {
                    return e;
                }
            }
            return UNKNOWN;
        }
    }

    /**
     * 账号状态枚举
     */
    public enum StatusEnum {
        DISABLE(0, "禁用"),
        NORMAL(1, "正常"),
        LOCKED(2, "锁定");

        private final Integer code;
        private final String desc;
        // 字典类型常量，关联sys_dict的type字段
        public static final String DICT_TYPE = "user_status";

        StatusEnum(Integer code, String desc) {
            this.code = code;
            this.desc = desc;
        }

        public Integer getCode() {
            return code;
        }

        public String getDesc() {
            return desc;
        }

        // 新增：通过code快速获取枚举
        public static StatusEnum getByCode(Integer code) {
            if (code == null) {
                return DISABLE;
            }
            for (StatusEnum e : values()) {
                if (e.code.equals(code)) {
                    return e;
                }
            }
            return DISABLE;
        }
    }

    // ==================== 序列化扩展（前端友好展示） ====================
    // 时间格式化器（静态常量，避免重复创建）
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * 格式化生日（前端展示用）
     */
    @JsonProperty("birthdayStr")
    public String getBirthdayStr() {
        return birthday == null ? null : birthday.format(DATE_FORMATTER);
    }

    /**
     * 格式化创建时间（前端展示用）
     */
    @JsonProperty("createTimeStr")
    public String getCreateTimeStr() {
        return createTime == null ? null : createTime.format(DATE_TIME_FORMATTER);
    }

    /**
     * 格式化最后登录时间（前端展示用）
     */
    @JsonProperty("lastLoginTimeStr")
    public String getLastLoginTimeStr() {
        return lastLoginTime == null ? null : lastLoginTime.format(DATE_TIME_FORMATTER);
    }

    /**
     * 性别描述（前端展示用）
     */
    @JsonProperty("genderDesc")
    public String getGenderDesc() {
        return GenderEnum.getByCode(gender).getDesc();
    }

    /**
     * 账号状态描述（前端展示用）
     */
    @JsonProperty("statusDesc")
    public String getStatusDesc() {
        return StatusEnum.getByCode(status).getDesc();
    }
}