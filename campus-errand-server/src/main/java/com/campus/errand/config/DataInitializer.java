package com.campus.errand.config;

import com.campus.errand.entity.SysUser;
import com.campus.errand.entity.TaskCategory;
import com.campus.errand.mapper.SysUserMapper;
import com.campus.errand.mapper.TaskCategoryMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

/**
 * 首次启动初始化演示账号与分类。
 * 密码统一为 123456，使用 BCrypt 加密后写入，避免明文或不正确的哈希值。
 */
@Slf4j
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private TaskCategoryMapper categoryMapper;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        initUsers();
        initCategories();
    }

    private void initUsers() {
        if (userMapper.selectCount(null) > 0) {
            return;
        }
        String pwd = passwordEncoder.encode("123456");
        List<SysUser> users = Arrays.asList(
                user("admin", pwd, "系统管理员", "admin", 100, "0.00"),
                user("runner01", pwd, "邱铭洋", "runner", 95, "20.00"),
                user("runner02", pwd, "林鸿泽", "runner", 88, "10.00"),
                user("runner03", pwd, "郭俊强", "runner", 92, "0.00"),
                user("2024001", pwd, "张正彬", "student", 90, "200.00"),
                user("2024002", pwd, "李思雨", "student", 90, "100.00")
        );
        users.forEach(userMapper::insert);
        log.info("已初始化演示账号：admin / runner01 / 2024001，密码均为 123456");
    }

    private SysUser user(String account, String pwd, String name, String role,
                         int credit, String balance) {
        SysUser u = new SysUser();
        u.setAccount(account);
        u.setPassword(pwd);
        u.setRealName(name);
        u.setPhone("13800000000");
        u.setRole(role);
        u.setCreditScore(credit);
        u.setBalance(new BigDecimal(balance));
        u.setFrozenAmount(BigDecimal.ZERO);
        u.setStatus(1);
        return u;
    }

    private void initCategories() {
        if (categoryMapper.selectCount(null) > 0) {
            return;
        }
        categoryMapper.insert(category("代取快递", "4.00", "件", 1));
        categoryMapper.insert(category("代买餐食", "3.00", "次", 2));
        categoryMapper.insert(category("打印复印", "2.00", "次", 3));
        categoryMapper.insert(category("文件送达", "5.00", "次", 4));
        categoryMapper.insert(category("排队代办", "8.00", "次", 5));
        categoryMapper.insert(category("其他跑腿", "5.00", "次", 6));
        log.info("已初始化 6 个任务分类");
    }

    private TaskCategory category(String name, String price, String unit, int sort) {
        TaskCategory c = new TaskCategory();
        c.setName(name);
        c.setBasePrice(new BigDecimal(price));
        c.setPriceUnit(unit);
        c.setSortOrder(sort);
        c.setStatus(1);
        return c;
    }
}
