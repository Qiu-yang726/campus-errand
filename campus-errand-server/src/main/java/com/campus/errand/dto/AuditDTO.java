package com.campus.errand.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 认证审核参数
 */
@Data
public class AuditDTO {

    @NotNull(message = "认证记录不能为空")
    private Long id;

    /** passed / rejected */
    @NotBlank(message = "请选择审核结果")
    private String auditStatus;

    private String auditRemark;
}
