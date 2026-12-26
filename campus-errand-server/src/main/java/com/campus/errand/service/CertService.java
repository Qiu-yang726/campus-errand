package com.campus.errand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.errand.common.BizException;
import com.campus.errand.dto.AuditDTO;
import com.campus.errand.dto.CertSubmitDTO;
import com.campus.errand.entity.RunnerCert;
import com.campus.errand.entity.SysUser;
import com.campus.errand.mapper.RunnerCertMapper;
import com.campus.errand.mapper.SysUserMapper;
import com.campus.errand.util.SeqUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 跑腿员认证与审核服务
 */
@Service
public class CertService {

    @Autowired
    private RunnerCertMapper certMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SeqUtil seqUtil;

    /** 提交认证：已有待审核或已通过记录时不允许重复提交 */
    public void submit(Long userId, CertSubmitDTO dto) {
        RunnerCert exist = certMapper.selectOne(new LambdaQueryWrapper<RunnerCert>()
                .eq(RunnerCert::getUserId, userId));
        if (exist != null && !"rejected".equals(exist.getAuditStatus())) {
            throw new BizException("已有认证记录，请勿重复提交");
        }
        RunnerCert cert = new RunnerCert();
        cert.setUserId(userId);
        cert.setRealName(dto.getRealName());
        cert.setStudentNo(dto.getStudentNo());
        cert.setIdCardNo(dto.getIdCardNo());
        cert.setIdCardFront(dto.getIdCardFront());
        cert.setIdCardBack(dto.getIdCardBack());
        cert.setAuditStatus("pending");
        if (exist == null) {
            certMapper.insert(cert);
        } else {
            cert.setId(exist.getId());
            certMapper.updateById(cert);
        }
    }

    public Page<RunnerCert> page(int pageNum, int pageSize, String auditStatus, String keyword) {
        LambdaQueryWrapper<RunnerCert> w = new LambdaQueryWrapper<>();
        if (auditStatus != null && !auditStatus.isEmpty()) {
            w.eq(RunnerCert::getAuditStatus, auditStatus);
        }
        if (keyword != null && !keyword.isEmpty()) {
            w.and(x -> x.like(RunnerCert::getRealName, keyword)
                    .or().like(RunnerCert::getStudentNo, keyword));
        }
        w.orderByDesc(RunnerCert::getCreateTime);
        return certMapper.selectPage(new Page<>(pageNum, pageSize), w);
    }

    /** 审核：通过时把账号升级为跑腿员并初始化信用分 */
    @Transactional(rollbackFor = Exception.class)
    public void audit(AuditDTO dto) {
        RunnerCert cert = certMapper.selectById(dto.getId());
        if (cert == null) {
            throw new BizException("认证记录不存在");
        }
        if ("rejected".equals(dto.getAuditStatus())
                && (dto.getAuditRemark() == null || dto.getAuditRemark().isEmpty())) {
            throw new BizException("驳回必须填写原因");
        }
        cert.setAuditStatus(dto.getAuditStatus());
        cert.setAuditRemark(dto.getAuditRemark());
        cert.setAuditTime(LocalDateTime.now());
        certMapper.updateById(cert);
        SysUser user = userMapper.selectById(cert.getUserId());
        if ("passed".equals(dto.getAuditStatus())) {
            user.setRole("runner");
            if (user.getCreditScore() == null || user.getCreditScore() == 0) {
                user.setCreditScore(90);
            }
            userMapper.updateById(user);
        }
    }

    public RunnerCert myCert(Long userId) {
        return certMapper.selectOne(new LambdaQueryWrapper<RunnerCert>()
                .eq(RunnerCert::getUserId, userId));
    }
}
