package com.campus.errand.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 提交评价参数
 */
@Data
public class ReviewAddDTO {

    @NotNull(message = "订单不能为空")
    private Long taskId;

    @NotNull(message = "被评价人不能为空")
    private Long toUserId;

    @NotNull(message = "请选择星级")
    @DecimalMin(value = "1.0", message = "评分范围 1 到 5 星")
    @DecimalMax(value = "5.0", message = "评分范围 1 到 5 星")
    private BigDecimal score;

    private String content;
}
