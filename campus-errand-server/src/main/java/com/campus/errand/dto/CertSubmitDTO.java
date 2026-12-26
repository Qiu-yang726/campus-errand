package com.campus.errand.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 提交实名认证参数
 */
@Data
public class CertSubmitDTO {

    @NotBlank(message = "请填写真实姓名")
    private String realName;

    @NotBlank(message = "请填写学号")
    private String studentNo;

    @NotBlank(message = "请填写身份证号")
    private String idCardNo;

    @NotBlank(message = "请上传证件正面照片")
    private String idCardFront;

    @NotBlank(message = "请上传证件反面照片")
    private String idCardBack;
}
