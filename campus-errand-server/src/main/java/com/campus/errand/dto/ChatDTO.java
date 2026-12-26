package com.campus.errand.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * AI 客服提问参数
 */
@Data
public class ChatDTO {

    /** 为空表示新会话 */
    private String sessionId;

    @NotBlank(message = "请输入问题")
    @Size(max = 500, message = "问题不超过 500 字")
    private String content;
}
