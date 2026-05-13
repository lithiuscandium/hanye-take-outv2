package fun.cyhgraph.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class RiderLoginDTO implements Serializable {

    /**
     * 与用户端同源的微信登录 code
     */
    private String code;

    /**
     * 登录时选择的骑手 id
     */
    private Integer riderId;

    /**
     * 首次绑定口令（仅在未绑定微信时需要）
     */
    private String bindCode;
}
