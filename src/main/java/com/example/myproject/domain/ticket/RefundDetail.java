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
@Table(name = "`t_refund_detail`")
public class RefundDetail {
    private Long id;                 // ID（主键，自增）
    private String orderNo;          // 订单号
    private Long refundId;           // 退票表ID
    private Long ticketId;           // 机票ID
    private BigDecimal refundFee;    // 退票费
    private Integer status;          // 状态（-1-已取消 0-申请 1-待退票 2-已退票 3-已退票退款）
    private BigDecimal expectedRefundAmount; // 预计退还金额
    private BigDecimal actualRefundAmount; // 实际退款金额
    private Date createTime;         // 创建时间
    private Date updateTime;         // 更新时间
}
