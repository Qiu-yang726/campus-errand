package com.campus.errand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI 客服会话表，记录每次问答与 Token 消耗
 */
@Data
@TableName("ai_session")
public class AiSession {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 会话编号，同一轮对话共用一个 */
    private String sessionId;

    private Long userId;

    private String role;

    /** user 提问内容 */
    private String question;

    /** assistant 回答内容 */
    private String answer;

    private Integer tokens;

    private Long costMs;

    private LocalDateTime createTime;
}
