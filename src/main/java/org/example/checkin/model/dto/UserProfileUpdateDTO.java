package org.example.checkin.model.dto;
import lombok.Data;
import jakarta.validation.constraints.Size;

@Data
public class UserProfileUpdateDTO {

    @Size(max = 50, message = "昵称长度不能超过50个字符")
    private String nickName;

    @Size(max = 255, message = "头像URL长度不合法")
    private String avatar;
}
