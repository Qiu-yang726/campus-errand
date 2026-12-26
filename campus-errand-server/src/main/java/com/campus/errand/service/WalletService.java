package com.campus.errand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.errand.common.BizException;
import com.campus.errand.entity.ErrandTask;
import com.campus.errand.entity.SysUser;
import com.campus.errand.entity.WalletRecord;
import com.campus.errand.mapper.SysUserMapper;
import com.campus.errand.mapper.WalletRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

/**
 * 钱包与佣金结算服务
 */
@Service
public class WalletService {

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private WalletRecordMapper recordMapper;

    @Value("${errand.commission-rate}")
    private BigDecimal commissionRate;

    @Value("${errand.withdraw-min}")
    private BigDecimal withdrawMin;

    @Value("${errand.recharge-min}")
    private BigDecimal rechargeMin;

    @Value("${errand.recharge-max}")
    private BigDecimal rechargeMax;

    /** 账户概览 */
    public Map<String, Object> summary(Long userId) {
        SysUser user = userMapper.selectById(userId);
        Map<String, Object> data = new HashMap<>();
        data.put("balance", user.getBalance());
        data.put("frozenAmount", user.getFrozenAmount());
        data.put("creditScore", user.getCreditScore());
        data.put("totalIncome", sumByType(userId, "income"));
        data.put("monthPay", sumByType(userId, "pay"));
        return data;
    }

    private BigDecimal sumByType(Long userId, String type) {
        return recordMapper.selectList(new LambdaQueryWrapper<WalletRecord>()
                        .eq(WalletRecord::getUserId, userId)
                        .eq(WalletRecord::getType, type))
                .stream().map(WalletRecord::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Page<WalletRecord> records(Long userId, int pageNum, int pageSize, String type) {
        LambdaQueryWrapper<WalletRecord> w = new LambdaQueryWrapper<WalletRecord>()
                .eq(WalletRecord::getUserId, userId)
                .orderByDesc(WalletRecord::getCreateTime);
        if (type != null && !type.isEmpty()) {
            w.eq(WalletRecord::getType, type);
        }
        return recordMapper.selectPage(new Page<>(pageNum, pageSize), w);
    }

    /** 充值：模拟支付，真实项目改为对接支付回调 */
    @Transactional(rollbackFor = Exception.class)
    public void recharge(Long userId, BigDecimal amount) {
        if (amount.compareTo(rechargeMin) < 0 || amount.compareTo(rechargeMax) > 0) {
            throw new BizException("单次充值金额为 " + rechargeMin + " 至 " + rechargeMax + " 元");
        }
        changeBalance(userId, amount, "recharge", null, "账户充值");
    }

    /** 提现：校验门槛与整数金额 */
    @Transactional(rollbackFor = Exception.class)
    public void withdraw(Long userId, BigDecimal amount) {
        SysUser user = userMapper.selectById(userId);
        if (user.getBalance().compareTo(withdrawMin) < 0) {
            throw new BizException("可用余额满 " + withdrawMin + " 元才可提现");
        }
        if (amount.compareTo(user.getBalance()) > 0) {
            throw new BizException("提现金额不能超过可用余额");
        }
        if (amount.stripTrailingZeros().scale() > 0) {
            throw new BizException("提现金额必须为整数元");
        }
        changeBalance(userId, amount.negate(), "withdraw", null, "余额提现");
    }

    /**
     * 余额变动唯一入口：加行锁 -> 计算新余额 -> 写回 -> 追加流水
     * 流水中保存变动后余额，任意时点都能逐笔复核
     */
    @Transactional(rollbackFor = Exception.class)
    public void changeBalance(Long userId, BigDecimal amount, String type,
                              Long taskId, String remark) {
        SysUser user = userMapper.selectForUpdate(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        BigDecimal after = user.getBalance().add(amount).setScale(2, RoundingMode.HALF_UP);
        if (after.compareTo(BigDecimal.ZERO) < 0) {
            throw new BizException("余额不足");
        }
        userMapper.updateBalance(userId, after);
        WalletRecord record = new WalletRecord();
        record.setUserId(userId);
        record.setType(type);
        record.setAmount(amount.setScale(2, RoundingMode.HALF_UP));
        record.setBalance(after);
        record.setRelatedTaskId(taskId);
        record.setRemark(remark);
        recordMapper.insert(record);
    }

    /** 发布任务时冻结悬赏金额 */
    @Transactional(rollbackFor = Exception.class)
    public void freezeForTask(SysUser user, ErrandTask task) {
        int rows = userMapper.freeze(user.getId(), task.getReward());
        if (rows != 1) {
            throw new BizException("余额不足，请先充值");
        }
        saveRecord(user.getId(), "pay", task.getReward().negate(),
                user.getBalance().subtract(task.getReward()), task.getId(), "发布任务冻结悬赏");
    }

    /** 取消或超时：冻结金额原路退回 */
    @Transactional(rollbackFor = Exception.class)
    public void refund(ErrandTask task) {
        SysUser user = userMapper.selectForUpdate(task.getUserId());
        userMapper.unfreeze(task.getUserId(), task.getReward());
        userMapper.updateBalance(task.getUserId(), user.getBalance().add(task.getReward()));
        saveRecord(task.getUserId(), "refund", task.getReward(),
                user.getBalance().add(task.getReward()), task.getId(), "任务取消，悬赏金额退回");
    }

    /** 订单完成：按比例抽成后结算给跑腿员 */
    @Transactional(rollbackFor = Exception.class)
    public void settle(ErrandTask task, Long platformUserId) {
        BigDecimal commission = task.getReward().multiply(commissionRate)
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal income = task.getReward().subtract(commission);
        userMapper.unfreeze(task.getUserId(), task.getReward());
        if (platformUserId != null) {
            changeBalance(platformUserId, commission, "commission", task.getId(), "平台佣金");
        }
        changeBalance(task.getRunnerId(), income, "income", task.getId(), "跑腿收入");
    }

    private void saveRecord(Long userId, String type, BigDecimal amount,
                            BigDecimal balance, Long taskId, String remark) {
        WalletRecord record = new WalletRecord();
        record.setUserId(userId);
        record.setType(type);
        record.setAmount(amount.setScale(2, RoundingMode.HALF_UP));
        record.setBalance(balance.setScale(2, RoundingMode.HALF_UP));
        record.setRelatedTaskId(taskId);
        record.setRemark(remark);
        recordMapper.insert(record);
    }
}
