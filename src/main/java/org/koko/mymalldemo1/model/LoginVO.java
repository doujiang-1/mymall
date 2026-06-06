package org.koko.mymalldemo1.model;

import lombok.Data;

@Data
public class LoginVO {
    private String token;
    private User user;
}