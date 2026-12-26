package com.campus.errand.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 充值 / 提现参数
 */
@Data
public class RechargeDTO {

    @NotNull(message = "请填写金额")
    @DecimalMin(value = "0.01", message = "金额必须大于 0")
    private BigDecimal amount;

    /** 模拟支付方式：alipay / wechat */
    private String payType;
}
