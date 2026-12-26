package com.campus.errand.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 钱包流水表，只追加不修改
 */
@Data
@TableName("wallet_record")
public class WalletRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    /** recharge / pay / income / commission / withdraw / refund */
    private String type;

    /** 变动金额，负数表示支出 */
    private BigDecimal amount;

    /** 变动后余额 */
    private BigDecimal balance;

    private Long relatedTaskId;

    private String remark;

    private LocalDateTime createTime;
}
