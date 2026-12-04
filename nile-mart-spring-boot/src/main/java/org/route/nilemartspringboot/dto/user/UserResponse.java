package org.route.nilemartspringboot.dto.user;

import lombok.Data;

@Data
public class UserResponse {
    private Integer id;
    private String name;
    private String email;
    private String phone;
}
