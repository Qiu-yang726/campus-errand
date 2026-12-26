package com.campus.errand.util;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 第三方大模型接口调用封装，失败时使用平台规则兜底，不抛异常
 */
@Slf4j
@Component
public class AiClient {

    @Value("${ai.api-url}")
    private String apiUrl;

    @Value("${ai.api-key}")
    private String apiKey;

    @Value("${ai.model}")
    private String model;

    @Value("${ai.timeout-seconds}")
    private int timeoutSeconds;

    @Value("${ai.max-tokens}")
    private int maxTokens;

    @Value("${ai.temperature}")
    private double temperature;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public static final String FALLBACK = "客服暂时无法响应，请稍后再试或转人工。";

    public String chat(List<Map<String, String>> messages) {
        Map<String, Object> body = new HashMap<>();
        body.put("model", model);
        body.put("messages", messages);
        body.put("temperature", temperature);
        body.put("max_tokens", maxTokens);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(apiUrl))
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(JSONUtil.toJsonStr(body)))
                .build();
        try {
            HttpResponse<String> resp = httpClient.send(request,
                    HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() != 200) {
                log.warn("大模型接口返回状态码 {}：{}", resp.statusCode(), resp.body());
                return localFallback(messages);
            }
            JSONObject json = JSONUtil.parseObj(resp.body());
            JSONArray choices = json.getJSONArray("choices");
            if (choices == null || choices.isEmpty()) {
                log.warn("大模型返回结构异常：{}", resp.body());
                return localFallback(messages);
            }
            String content = choices.getJSONObject(0).getJSONObject("message").getStr("content");
            return content == null || content.isBlank() ? localFallback(messages) : content;
        } catch (Exception e) {
            log.warn("调用大模型接口失败，改用本地规则回复：{}", e.getMessage());
            return localFallback(messages);
        }
    }

    /** 大模型不可用时的本地规则兜底，基于平台规则给出可用回复 */
    private String localFallback(List<Map<String, String>> messages) {
        String question = "";
        for (int i = messages.size() - 1; i >= 0; i--) {
            if ("user".equals(messages.get(i).get("role"))) {
                question = messages.get(i).get("content");
                break;
            }
        }
        if (question == null) question = "";
        if (question.contains("接单") || question.contains("没人") || question.contains("抢单")) {
            return "任务长时间无人接单，可适当提高悬赏或取消订单（悬赏原路退回）。跑腿员需实名认证通过、信用分不低于 60 且进行中订单少于 3 单才能抢单。";
        }
        if (question.contains("取消") || question.contains("退款") || question.contains("超时") || question.contains("过期")) {
            return "仅「待接单」状态的订单可由发布人主动取消，悬赏金额原路退回余额；超过截止时间仍未完成的订单由系统自动释放并退款。";
        }
        if (question.contains("认证") || question.contains("实名") || question.contains("跑腿员")) {
            return "在「我的认证」页面提交真实姓名、学号、身份证号及证件照片，管理员审核通过后即可抢单，通常 1 个工作日内处理。";
        }
        if (question.contains("信用分")) {
            return "信用分初始 90 分，范围 0–100：5 星 +2、4 星 +1、3 星不变、2 星 -2、1 星 -4；低于 60 分将暂停接单。";
        }
        if (question.contains("提现") || question.contains("充值") || question.contains("钱包") || question.contains("余额")) {
            return "单次充值 1–500 元；余额满 10 元可提现，提现金额为整数元，T+1 到账。演示环境充值与提现为模拟流程。";
        }
        if (question.contains("佣金") || question.contains("抽成") || question.contains("结算")) {
            return "订单完成时平台按 10% 抽取服务费，剩余 90% 结算给跑腿员，发布人冻结的悬赏金额同步解冻。";
        }
        if (question.contains("注册") || question.contains("密码") || question.contains("账号")) {
            return "在登录页切换「注册」即可创建学生或跑腿员账号，密码 6–20 位；登录后在右上角「修改密码」可更换密码。管理员账号由系统分配。";
        }
        return FALLBACK;
    }
}
