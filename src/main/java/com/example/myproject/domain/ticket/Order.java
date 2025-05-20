package com.example.myproject.domain.ticket;

import lombok.Data;

import javax.persistence.Table;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zhouxy
 * @date 2025年05月19日 16:03
 */

@Data
@Table(name = "`t_order`")
public class Order {
    private String orderNo;          // 订单号（主键）
    private String userId;           // 用户ID
    private String ticketOrderNo;    // 票务侧订单号
    private String supplierOrderNo;  // 供应商订单号
    private String parentOrderNo;    // 父订单号
    private BigDecimal totalPrice;   // 总价
    private String status;           // 状态（CC-已取消 WP-待支付 WT-待出票 AT-已出票 AU-已使用 RI-退票中 AR-已退票 RM-已退款， CI-改升中， AC-已改升）
    private String tripType;         // 行程类型（单程，往返，中转）
    private Date tripStartTime;      // 行程起始时间
    private Date tripEndTime;        // 行程结束时间
    private String contactPhone;     // 联系电话
    private Date bookingTime;        // 预定时间
    private Boolean isChanged;       // 是否改期
    private Boolean isRefunded;      // 是否退票
    private Date createTime;         // 创建时间
    private Date updateTime;         // 更新时间
}