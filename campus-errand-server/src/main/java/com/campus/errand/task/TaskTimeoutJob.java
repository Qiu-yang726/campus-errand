package com.campus.errand.task;

import com.campus.errand.entity.ErrandTask;
import com.campus.errand.mapper.ErrandTaskMapper;
import com.campus.errand.service.WalletService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 超时任务释放：每 5 分钟扫描一次，把超过截止时间仍未完成的任务置为超时并原路退款
 */
@Slf4j
@Component
public class TaskTimeoutJob {

    @Autowired
    private ErrandTaskMapper taskMapper;

    @Autowired
    private WalletService walletService;

    @Scheduled(cron = "0 */5 * * * ?")
    public void releaseExpired() {
        List<ErrandTask> list = taskMapper.listExpired();
        if (list.isEmpty()) {
            return;
        }
        for (ErrandTask task : list) {
            try {
                taskMapper.updateStatus(task.getId(), "expired");
                walletService.refund(task);
                log.info("释放超时任务 {}，退回 {} 元", task.getTaskNo(), task.getReward());
            } catch (Exception e) {
                log.error("释放超时任务失败：{}", task.getTaskNo(), e);
            }
        }
    }
}
