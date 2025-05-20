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
@Table(name = "`t_ticket`")
public class Ticket {
    private Long id;                 // ID（主键，自增）
    private String orderNo;          // 订单号
    private String ticketOrderNo;    // 票务侧订单号
    private String supplierOrderNo;  // 供应商订单号
    private String status;           // 状态
    private BigDecimal facePrice;    // 票面价
    private BigDecimal salePrice;    // 销售价
    private BigDecimal fuelSurcharge;// 燃油
    private BigDecimal airportTax;   // 机建
    private String flightType;       // 航程类型（去程，返程）
    private Integer flightSeq;       // 航程序号
    private Boolean isChanged;       // 是否改期
    private Boolean isRefunded;      // 是否退票
    private Date createTime;         // 创建时间
    private Date updateTime;         // 更新时间
}
