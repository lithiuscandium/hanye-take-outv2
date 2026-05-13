package fun.cyhgraph.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * H5 账号认证（登录/注册）
 */
@Data
public class H5AuthDTO implements Serializable {

    /**
     * USER / RIDER
     */
    private String role;

    private String name;

    private String phone;

    private String password;
}
