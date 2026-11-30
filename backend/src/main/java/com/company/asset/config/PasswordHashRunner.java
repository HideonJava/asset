package com.company.asset.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.company.asset.modules.system.entity.SysUser;
import com.company.asset.modules.system.mapper.SysUserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 确保测试账号 admin/admin123 密码可用（兼容不同 BCrypt 实现）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PasswordHashRunner implements CommandLineRunner {

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        SysUser admin = userMapper.selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, "admin"));
        if (admin != null && !passwordEncoder.matches("admin123", admin.getPassword())) {
            admin.setPassword(passwordEncoder.encode("admin123"));
            userMapper.updateById(admin);
            log.info("已重置 admin 密码为 admin123");
        }
        for (String username : new String[]{"asset01", "dept01", "approver01"}) {
            SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));
            if (user != null && !passwordEncoder.matches("admin123", user.getPassword())) {
                user.setPassword(passwordEncoder.encode("admin123"));
                userMapper.updateById(user);
            }
        }
    }
}
