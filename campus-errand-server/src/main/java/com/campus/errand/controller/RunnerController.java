package com.campus.errand.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.errand.common.Result;
import com.campus.errand.dto.AuditDTO;
import com.campus.errand.dto.CertSubmitDTO;
import com.campus.errand.entity.RunnerCert;
import com.campus.errand.service.CertService;
import com.campus.errand.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 跑腿员认证与审核接口
 */
@RestController
@RequestMapping("/api/runner")
public class RunnerController {

    @Autowired
    private CertService certService;

    /** 提交实名认证 */
    @PostMapping("/cert")
    public Result<Void> submit(@RequestBody @Valid CertSubmitDTO dto) {
        certService.submit(UserContext.getUserId(), dto);
        return Result.ok();
    }

    /** 我的认证记录 */
    @GetMapping("/cert/mine")
    public Result<RunnerCert> mine() {
        return Result.ok(certService.myCert(UserContext.getUserId()));
    }

    /** 认证列表（管理员） */
    @GetMapping("/page")
    public Result<Page<RunnerCert>> page(@RequestParam(defaultValue = "1") int pageNum,
                                         @RequestParam(defaultValue = "10") int pageSize,
                                         @RequestParam(required = false) String auditStatus,
                                         @RequestParam(required = false) String keyword) {
        return Result.ok(certService.page(pageNum, pageSize, auditStatus, keyword));
    }

    /** 审核（管理员） */
    @PutMapping("/audit")
    public Result<Void> audit(@RequestBody @Valid AuditDTO dto) {
        certService.audit(dto);
        return Result.ok();
    }
}
