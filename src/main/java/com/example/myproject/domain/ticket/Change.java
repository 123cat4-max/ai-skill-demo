package com.example.myproject.domain.ticket;

import lombok.Data;

import javax.persistence.Table;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zhouxy
 * @date 2025年05月19日 16:05
 */

@Data
@Table(name = "`t_change`")
public class Change {
    private Long id;                 // ID（主键，自增）
    private String orderNo;          // 订单号
    private String newOrderNo;       // 改期新单订单号
    private Integer status;          // 状态（-1-已取消 0-申请 1-待改期 2-已改期）
    private BigDecimal changeFee;    // 改期费
    private Date createTime;         // 创建时间
    private Date updateTime;         // 更新时间
}
