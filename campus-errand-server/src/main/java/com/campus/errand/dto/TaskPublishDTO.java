package com.campus.errand.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 发布任务请求参数
 */
@Data
public class TaskPublishDTO {

    @NotNull(message = "请选择任务分类")
    private Long categoryId;

    @NotBlank(message = "请填写任务标题")
    private String title;

    private String description;

    @NotBlank(message = "请填写取件地点")
    private String pickupAddr;

    @NotBlank(message = "请填写送达地点")
    private String receiveAddr;

    @NotNull(message = "请填写悬赏金额")
    @DecimalMin(value = "0.01", message = "悬赏金额必须大于 0")
    private BigDecimal reward;

    @NotNull(message = "请选择送达截止时间")
    private LocalDateTime deadline;

    @NotBlank(message = "请填写联系电话")
    private String contactPhone;

    private String images;

    private BigDecimal pickupLat;

    private BigDecimal pickupLng;
}
