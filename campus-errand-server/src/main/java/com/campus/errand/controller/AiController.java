package com.campus.errand.controller;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.errand.common.BizException;
import com.campus.errand.common.Result;
import com.campus.errand.dto.ChatDTO;
import com.campus.errand.entity.AiSession;
import com.campus.errand.entity.SysUser;
import com.campus.errand.mapper.AiSessionMapper;
import com.campus.errand.mapper.SysUserMapper;
import com.campus.errand.util.AiClient;
import com.campus.errand.util.SensitiveUtil;
import com.campus.errand.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI 智能客服接口：组装提示词与上下文 -> 调用大模型 -> 保存会话
 */
@RestController
@RequestMapping("/api/ai")
public class AiController {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Autowired
    private AiClient aiClient;

    @Autowired
    private AiSessionMapper sessionMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private SensitiveUtil sensitiveUtil;

    @PostMapping("/chat")
    public Result<Map<String, Object>> chat(@RequestBody @Valid ChatDTO dto) {
        Long userId = UserContext.getUserId();
        if (sensitiveUtil.contains(dto.getContent())) {
            throw new BizException("问题包含不合规内容，请修改后重试");
        }
        String sessionId = StrUtil.isBlank(dto.getSessionId())
                ? "CS" + LocalDateTime.now().format(DAY) + "-" + IdUtil.getSnowflakeNextIdStr().substring(12)
                : dto.getSessionId();
        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(message("system", systemPrompt()));
        // 取最近 3 轮历史，拼成 6 条消息
        List<AiSession> history = sessionMapper.selectList(new LambdaQueryWrapper<AiSession>()
                .eq(AiSession::getSessionId, sessionId)
                .orderByDesc(AiSession::getCreateTime)
                .last("limit 3"));
        for (int i = history.size() - 1; i >= 0; i--) {
            AiSession s = history.get(i);
            messages.add(message("user", s.getQuestion()));
            messages.add(message("assistant", s.getAnswer()));
        }
        messages.add(message("user", dto.getContent()));

        long start = System.currentTimeMillis();
        String reply = aiClient.chat(messages);
        long cost = System.currentTimeMillis() - start;
        reply = sensitiveUtil.filter(reply);

        AiSession record = new AiSession();
        record.setSessionId(sessionId);
        record.setUserId(userId);
        record.setRole("assistant");
        record.setQuestion(dto.getContent());
        record.setAnswer(reply);
        record.setTokens(estimateTokens(dto.getContent()) + estimateTokens(reply));
        record.setCostMs(cost);
        sessionMapper.insert(record);

        Map<String, Object> data = new HashMap<>();
        data.put("sessionId", sessionId);
        data.put("reply", reply);
        data.put("tokensUsed", record.getTokens());
        return Result.ok(data);
    }

    @GetMapping("/history")
    public Result<List<AiSession>> history(@RequestParam String sessionId,
                                           @RequestParam(defaultValue = "20") int limit) {
        return Result.ok(sessionMapper.selectList(new LambdaQueryWrapper<AiSession>()
                .eq(AiSession::getSessionId, sessionId)
                .orderByAsc(AiSession::getCreateTime)
                .last("limit " + Math.min(limit, 50))));
    }

    private Map<String, String> message(String role, String content) {
        Map<String, String> m = new HashMap<>();
        m.put("role", role);
        m.put("content", content);
        return m;
    }

    private String systemPrompt() {
        SysUser user = userMapper.selectById(UserContext.getUserId());
        return "你是校园跑腿平台“帮帮跑”的客服助手。平台规则：订单完成时平台按 10% 抽成，"
                + "跑腿员实收 90%；提现门槛 10 元；任务无人接单可加价或取消，取消后悬赏金额原路退回；"
                + "超过截止时间未完成的订单由系统自动释放并退款；信用分低于 60 的跑腿员暂停接单。"
                + "当前用户：" + user.getRealName() + "，角色：" + user.getRole()
                + "。请用简洁中文回答，不超过 150 字，不要编造平台没有的规则。";
    }

    private int estimateTokens(String text) {
        return text == null ? 0 : text.length();
    }
}
