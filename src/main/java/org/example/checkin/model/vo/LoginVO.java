package org.example.checkin.model.vo;

import lombok.Data;

@Data
public class LoginVO {

    private String token;

    private Long id;

    public LoginVO(String token, Long id) {
        this.token = token;
        this.id = id;
    }
}
