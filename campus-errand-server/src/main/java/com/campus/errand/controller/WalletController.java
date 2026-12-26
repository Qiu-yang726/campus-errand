package com.campus.errand.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.errand.common.Result;
import com.campus.errand.dto.RechargeDTO;
import com.campus.errand.entity.WalletRecord;
import com.campus.errand.service.WalletService;
import com.campus.errand.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/**
 * 钱包接口
 */
@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    @Autowired
    private WalletService walletService;

    /** 账户概览 */
    @GetMapping("/summary")
    public Result<Map<String, Object>> summary() {
        return Result.ok(walletService.summary(UserContext.getUserId()));
    }

    /** 流水列表 */
    @GetMapping("/records")
    public Result<Page<WalletRecord>> records(@RequestParam(defaultValue = "1") int pageNum,
                                              @RequestParam(defaultValue = "10") int pageSize,
                                              @RequestParam(required = false) String type) {
        return Result.ok(walletService.records(UserContext.getUserId(), pageNum, pageSize, type));
    }

    /** 充值 */
    @PostMapping("/recharge")
    public Result<Void> recharge(@RequestBody @Valid RechargeDTO dto) {
        walletService.recharge(UserContext.getUserId(), dto.getAmount());
        return Result.ok();
    }

    /** 提现 */
    @PostMapping("/withdraw")
    public Result<Void> withdraw(@RequestBody @Valid RechargeDTO dto) {
        walletService.withdraw(UserContext.getUserId(), dto.getAmount());
        return Result.ok();
    }
}
