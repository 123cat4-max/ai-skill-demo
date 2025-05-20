package com.example.myproject.domain.ticket;

import lombok.Data;

import javax.persistence.Table;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zhouxy
 * @date 2025年05月19日 16:04
 */

@Data
@Table(name = "`t_payment`")
public class Payment {
    private Long id;                 // ID（主键，自增）
    private String orderNo;          // 订单号
    private BigDecimal expectedAmount; // 预计支付价格
    private BigDecimal actualAmount; // 实际支付价格
    private Integer status;          // 状态（1-取消 0-待支付 1-已支付 2-支付失败）
    private Date createTime;         // 创建时间
    private Date updateTime;         // 更新时间
}
