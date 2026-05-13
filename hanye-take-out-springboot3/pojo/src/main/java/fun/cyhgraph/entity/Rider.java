package fun.cyhgraph.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 骑手
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Rider implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;
    private String name;
    private String phone;
    /**
     * H5 账号登录密码（SHA-256）
     */
    private String password;
    /**
     * 绑定的微信 openid
     */
    private String wxOpenid;
    /**
     * 首次绑定码（模拟账号口令）
     */
    private String bindCode;
    /**
     * 1-在线 0-离线
     */
    private Integer status;
    /**
     * 最大并单数
     */
    private Integer maxLoad;
    /**
     * 平均速度(米/秒)
     */
    private BigDecimal speedMps;
    /**
     * 当前所在路网节点
     */
    private Integer currentNodeId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
