package com.campus.errand.dto;

import lombok.Data;

/**
 * 订单状态流转参数
 */
@Data
public class StatusDTO {

    /** delivering / finished / cancelled */
    private String targetStatus;

    /** 送达凭证，完成订单时必填 */
    private String proofImage;

    private String cancelReason;
}
