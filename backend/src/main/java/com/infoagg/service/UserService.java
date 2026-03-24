package com.infoagg.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.infoagg.entity.User;
import com.infoagg.exception.BusinessException;
import com.infoagg.mapper.UserMapper;
import com.infoagg.utils.JwtUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户服务
 */
@Slf4j
@Service
public class UserService extends ServiceImpl<UserMapper, User> {

    @Autowired
    private JwtUtils jwtUtils;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * 用户注册
     */
    public User register(String username, String password, String nickname, String email, String phone) {
        // 检查用户名是否已存在
        if (getByUsername(username) != null) {
            throw BusinessException.of("用户名已存在");
        }

        // 检查邮箱是否已存在
        if (StringUtils.hasText(email) && getByEmail(email) != null) {
            throw BusinessException.of("邮箱已被注册");
        }

        // 检查手机号是否已存在
        if (StringUtils.hasText(phone) && getByPhone(phone) != null) {
            throw BusinessException.of("手机号已被注册");
        }

        // 创建用户
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email);
        user.setPhone(phone);
        user.setNickname(StringUtils.hasText(nickname) ? nickname : username);
        user.setRole(0); // 普通用户
        user.setStatus(1); // 正常状态

        save(user);
        return user;
    }

    /**
     * 用户登录
     */
    public Map<String, Object> login(String username, String password, String ip) {
        User user = getByUsername(username);
        if (user == null) {
            throw BusinessException.of("用户不存在");
        }

        if (user.getStatus() != 1) {
            throw BusinessException.of("账号已被禁用");
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw BusinessException.of("密码错误");
        }

        // 更新登录信息
        user.setLastLoginTime(LocalDateTime.now());
        user.setLastLoginIp(ip);
        updateById(user);

        // 生成token
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRole());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", sanitizeUser(user));

        return result;
    }

    /**
     * 修改密码
     */
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = getById(userId);
        if (user == null) {
            throw BusinessException.of("用户不存在");
        }

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw BusinessException.of("原密码错误");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        updateById(user);
    }

    /**
     * 更新用户信息
     */
    public User updateUserInfo(Long userId, String nickname, String avatar, String email, String phone) {
        User user = getById(userId);
        if (user == null) {
            throw BusinessException.of("用户不存在");
        }

        // 检查邮箱是否被其他用户使用
        if (StringUtils.hasText(email) && !email.equals(user.getEmail())) {
            User existUser = getByEmail(email);
            if (existUser != null && !existUser.getId().equals(userId)) {
                throw BusinessException.of("邮箱已被其他用户使用");
            }
            user.setEmail(email);
        }

        // 检查手机号是否被其他用户使用
        if (StringUtils.hasText(phone) && !phone.equals(user.getPhone())) {
            User existUser = getByPhone(phone);
            if (existUser != null && !existUser.getId().equals(userId)) {
                throw BusinessException.of("手机号已被其他用户使用");
            }
            user.setPhone(phone);
        }

        if (StringUtils.hasText(nickname)) {
            user.setNickname(nickname);
        }
        if (StringUtils.hasText(avatar)) {
            user.setAvatar(avatar);
        }

        updateById(user);
        return sanitizeUser(user);
    }

    /**
     * 根据用户名查询
     */
    public User getByUsername(String username) {
        return getOne(new LambdaQueryWrapper<User>().eq(User::getUsername, username));
    }

    /**
     * 根据邮箱查询
     */
    public User getByEmail(String email) {
        return getOne(new LambdaQueryWrapper<User>().eq(User::getEmail, email));
    }

    /**
     * 根据手机号查询
     */
    public User getByPhone(String phone) {
        return getOne(new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
    }

    /**
     * 分页查询用户列表（管理员）
     */
    public IPage<User> getUserPage(Page<User> page, String keyword, Integer role, Integer status) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(User::getUsername, keyword)
                    .or().like(User::getNickname, keyword)
                    .or().like(User::getEmail, keyword));
        }
        if (role != null) {
            wrapper.eq(User::getRole, role);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        wrapper.orderByDesc(User::getCreatedTime);

        IPage<User> result = page(page, wrapper);
        result.getRecords().forEach(this::sanitizeUser);
        return result;
    }

    /**
     * 禁用/启用用户
     */
    public void toggleUserStatus(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw BusinessException.of("用户不存在");
        }
        if (user.getRole() == 1) {
            throw BusinessException.of("不能操作管理员账号");
        }
        user.setStatus(user.getStatus() == 1 ? 0 : 1);
        updateById(user);
    }

    /**
     * 重置用户密码
     */
    public void resetPassword(Long userId, String newPassword) {
        User user = getById(userId);
        if (user == null) {
            throw BusinessException.of("用户不存在");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        updateById(user);
    }

    /**
     * 绑定微信
     */
    public void bindWechat(Long userId, String openId, String unionId) {
        User user = getById(userId);
        if (user == null) {
            throw BusinessException.of("用户不存在");
        }
        user.setWechatOpenid(openId);
        user.setWechatUnionid(unionId);
        updateById(user);
    }

    /**
     * 清除敏感信息
     */
    private User sanitizeUser(User user) {
        if (user != null) {
            user.setPassword(null);
        }
        return user;
    }

    /**
     * 统计用户总数
     */
    public long countTotal() {
        return count();
    }

    /**
     * 统计今日新增用户
     */
    public long countTodayNew() {
        LocalDateTime today = LocalDateTime.now().toLocalDate().atStartOfDay();
        return count(new LambdaQueryWrapper<User>().ge(User::getCreatedTime, today));
    }

    /**
     * 检查用户是否为管理员
     */
    public boolean isAdmin(Long userId) {
        User user = getById(userId);
        return user != null && user.getRole() == 1;
    }
}
