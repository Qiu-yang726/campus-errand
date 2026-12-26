package com.campus.errand.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.errand.common.BizException;
import com.campus.errand.dto.StatusDTO;
import com.campus.errand.dto.TaskPublishDTO;
import com.campus.errand.dto.TaskQueryDTO;
import com.campus.errand.entity.ErrandTask;
import com.campus.errand.entity.RunnerCert;
import com.campus.errand.entity.SysUser;
import com.campus.errand.entity.TaskCategory;
import com.campus.errand.mapper.ErrandTaskMapper;
import com.campus.errand.mapper.RunnerCertMapper;
import com.campus.errand.mapper.SysUserMapper;
import com.campus.errand.mapper.TaskCategoryMapper;
import com.campus.errand.util.GeoUtil;
import com.campus.errand.util.SensitiveUtil;
import com.campus.errand.util.SeqUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 跑腿任务与订单流转服务
 */
@Service
public class TaskService {

    @Autowired
    private ErrandTaskMapper taskMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private TaskCategoryMapper categoryMapper;

    @Autowired
    private RunnerCertMapper certMapper;

    @Autowired
    private WalletService walletService;

    @Autowired
    private SensitiveUtil sensitiveUtil;

    @Autowired
    private SeqUtil seqUtil;

    @Value("${errand.max-running-orders}")
    private Integer maxRunningOrders;

    @Value("${errand.min-credit-score}")
    private Integer minCreditScore;

    /** 发布任务：校验 -> 冻结悬赏 -> 落库 -> 写流水 */
    @Transactional(rollbackFor = Exception.class)
    public Long publish(Long userId, TaskPublishDTO dto) {
        if (dto.getDeadline().isBefore(LocalDateTime.now())) {
            throw new BizException("截止时间必须晚于当前时间");
        }
        if (sensitiveUtil.contains(dto.getTitle() + dto.getDescription())) {
            throw new BizException("任务内容包含违禁词，请修改后重试");
        }
        SysUser user = userMapper.selectById(userId);
        if (user.getBalance().compareTo(dto.getReward()) < 0) {
            throw new BizException("余额不足，请先充值");
        }
        ErrandTask task = new ErrandTask();
        task.setTaskNo(seqUtil.nextTaskNo());
        task.setUserId(userId);
        task.setCategoryId(dto.getCategoryId());
        task.setTitle(dto.getTitle());
        task.setDescription(dto.getDescription());
        task.setPickupAddr(dto.getPickupAddr());
        task.setReceiveAddr(dto.getReceiveAddr());
        task.setPickupLat(dto.getPickupLat());
        task.setPickupLng(dto.getPickupLng());
        task.setReward(dto.getReward());
        task.setDeadline(dto.getDeadline());
        task.setContactPhone(dto.getContactPhone());
        task.setImages(dto.getImages());
        task.setStatus("pending");
        taskMapper.insert(task);
        walletService.freezeForTask(user, task);
        return task.getId();
    }

    /** 分页查询，支持关键字、分类、地点、状态与"我的"范围 */
    public Page<ErrandTask> page(Long userId, String role, TaskQueryDTO q) {
        LambdaQueryWrapper<ErrandTask> w = new LambdaQueryWrapper<>();
        if (q.getKeyword() != null && !q.getKeyword().isEmpty()) {
            w.and(x -> x.like(ErrandTask::getTaskNo, q.getKeyword())
                    .or().like(ErrandTask::getTitle, q.getKeyword()));
        }
        if (q.getCategoryId() != null) {
            w.eq(ErrandTask::getCategoryId, q.getCategoryId());
        }
        if (q.getPickupAddr() != null && !q.getPickupAddr().isEmpty()) {
            w.like(ErrandTask::getPickupAddr, q.getPickupAddr());
        }
        if (q.getStatus() != null && !q.getStatus().isEmpty()) {
            w.eq(ErrandTask::getStatus, q.getStatus());
        }
        if ("mine".equals(q.getScope())) {
            w.eq(ErrandTask::getUserId, userId);
        } else if ("taken".equals(q.getScope())) {
            w.eq(ErrandTask::getRunnerId, userId);
        }
        w.orderByDesc(ErrandTask::getCreateTime);
        Page<ErrandTask> page = taskMapper.selectPage(new Page<>(q.getPageNum(), q.getPageSize()), w);
        fillNames(page.getRecords());
        return page;
    }

    /** 补全分类名、发布人、接单人，避免前端做二次查询 */
    public void fillNames(List<ErrandTask> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Map<Long, String> cate = categoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(TaskCategory::getId, TaskCategory::getName));
        List<Long> ids = new ArrayList<>();
        list.forEach(t -> {
            ids.add(t.getUserId());
            if (t.getRunnerId() != null) {
                ids.add(t.getRunnerId());
            }
        });
        Map<Long, String> users = userMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(SysUser::getId, SysUser::getRealName));
        list.forEach(t -> {
            t.setCategoryName(cate.get(t.getCategoryId()));
            t.setPublisherName(users.get(t.getUserId()));
            t.setRunnerName(users.get(t.getRunnerId()));
        });
    }

    public ErrandTask detail(Long id) {
        ErrandTask task = taskMapper.selectById(id);
        if (task == null) {
            throw new BizException("任务不存在或已删除");
        }
        fillNames(java.util.Collections.singletonList(task));
        return task;
    }

    /** 取消任务：仅发布人，且只有待接单可取消 */
    @Transactional(rollbackFor = Exception.class)
    public void cancel(Long taskId, Long userId, String reason) {
        ErrandTask task = detail(taskId);
        if (!task.getUserId().equals(userId)) {
            throw new BizException("只能取消自己发布的任务");
        }
        if (!"pending".equals(task.getStatus())) {
            throw new BizException("任务已被接单，无法取消");
        }
        taskMapper.cancel(taskId, reason == null ? "发布人主动取消" : reason);
        walletService.refund(task);
    }

    /** 抢单：认证 -> 信用分 -> 进行中订单数 -> 条件更新抢锁 */
    @Transactional(rollbackFor = Exception.class)
    public void accept(Long taskId, Long runnerId) {
        RunnerCert cert = certMapper.selectOne(new LambdaQueryWrapper<RunnerCert>()
                .eq(RunnerCert::getUserId, runnerId));
        if (cert == null || !"passed".equals(cert.getAuditStatus())) {
            throw new BizException("请先完成实名认证");
        }
        SysUser runner = userMapper.selectById(runnerId);
        if (runner.getCreditScore() < minCreditScore) {
            throw new BizException("信用分低于 " + minCreditScore + "，暂时无法接单");
        }
        Long running = taskMapper.countRunning(runnerId);
        if (running != null && running >= maxRunningOrders) {
            throw new BizException("进行中的订单已达 " + maxRunningOrders + " 单，请先完成配送");
        }
        int rows = taskMapper.acceptTask(taskId, runnerId);
        if (rows != 1) {
            throw new BizException("手慢了，任务已被他人接单");
        }
    }

    /** 状态流转：delivering / finished，校验合法路径 */
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(Long taskId, Long operatorId, StatusDTO dto, Long platformUserId) {
        ErrandTask task = detail(taskId);
        String target = dto.getTargetStatus();
        if ("delivering".equals(target)) {
            if (!"accepted".equals(task.getStatus())) {
                throw new BizException("只有已接单的订单才能开始配送");
            }
            if (!operatorId.equals(task.getRunnerId())) {
                throw new BizException("只能操作自己接的订单");
            }
            taskMapper.updateStatus(taskId, "delivering");
        } else if ("finished".equals(target)) {
            if (!"delivering".equals(task.getStatus())) {
                throw new BizException("只有配送中的订单才能确认送达");
            }
            if (!operatorId.equals(task.getRunnerId())) {
                throw new BizException("只能操作自己接的订单");
            }
            if (dto.getProofImage() == null || dto.getProofImage().isEmpty()) {
                throw new BizException("请上传送达凭证");
            }
            taskMapper.finish(taskId, dto.getProofImage());
            walletService.settle(task, platformUserId);
        } else {
            throw new BizException("不支持的目标状态：" + target);
        }
    }

    /** 附近任务：矩形粗筛 + 球面距离精算 + 按距离排序 */
    public List<ErrandTask> nearby(double lat, double lng, int radius) {
        double dLat = radius / 111000.0;
        double dLng = radius / (111000.0 * Math.cos(Math.toRadians(lat)));
        List<ErrandTask> list = taskMapper.listByBox(lat - dLat, lat + dLat, lng - dLng, lng + dLng);
        list.forEach(t -> {
            if (t.getPickupLat() != null && t.getPickupLng() != null) {
                t.setDistance(GeoUtil.distance(lat, lng,
                        t.getPickupLat().doubleValue(), t.getPickupLng().doubleValue()));
            } else {
                t.setDistance(-1.0);
            }
        });
        fillNames(list);
        return list.stream()
                .filter(t -> t.getDistance() != null && (t.getDistance() <= radius || t.getDistance() < 0))
                .sorted(Comparator.comparing(ErrandTask::getDistance))
                .collect(Collectors.toList());
    }

    /** 订单状态时间轴 */
    public Map<String, Object> track(Long taskId) {
        ErrandTask task = detail(taskId);
        Map<String, Object> data = new HashMap<>();
        data.put("taskNo", task.getTaskNo());
        data.put("status", task.getStatus());
        data.put("createTime", task.getCreateTime());
        data.put("acceptTime", task.getAcceptTime());
        data.put("finishTime", task.getFinishTime());
        return data;
    }
}
