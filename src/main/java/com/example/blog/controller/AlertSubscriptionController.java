package com.example.blog.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.blog.common.Result;
import com.example.blog.entity.AlertSubscription;
import com.example.blog.entity.User;
import com.example.blog.service.AlertSubscriptionService;
import com.example.blog.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 警情订阅控制器
 */
@RestController
@RequestMapping("/alert-subscriptions")
public class AlertSubscriptionController {
    
    @Autowired
    private AlertSubscriptionService alertSubscriptionService;
    
    @Autowired
    private UserService userService;
    
    /**
     * 创建订阅
     */
    @PostMapping
    public Result<?> create(@RequestBody AlertSubscription subscription) {
        try {
            // 获取当前登录用户ID
            Long userId = getCurrentUserId();
            if (userId == null) {
                return Result.error("未登录");
            }
            
            subscription.setUserId(userId);
            boolean success = alertSubscriptionService.createSubscription(subscription);
            
            if (success) {
                return Result.success(subscription);
            } else {
                return Result.error("创建订阅失败");
            }
        } catch (Exception e) {
            return Result.error("创建订阅异常: " + e.getMessage());
        }
    }
    
    /**
     * 更新订阅
     */
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody AlertSubscription subscription) {
        try {
            // 获取当前登录用户ID
            Long userId = getCurrentUserId();
            if (userId == null) {
                return Result.error("未登录");
            }
            
            // 查询原订阅信息
            AlertSubscription existingSubscription = alertSubscriptionService.getSubscriptionById(id);
            if (existingSubscription == null) {
                return Result.error("订阅不存在");
            }
            
            // 验证是否为当前用户的订阅，管理员除外
            String userRole = getCurrentUserRole();
            if (!existingSubscription.getUserId().equals(userId) && !"ADMIN".equals(userRole)) {
                return Result.error("无权限修改此订阅");
            }
            
            subscription.setId(id);
            // 保留原用户ID
            subscription.setUserId(existingSubscription.getUserId());
            
            boolean success = alertSubscriptionService.updateSubscription(subscription);
            
            if (success) {
                return Result.success(subscription);
            } else {
                return Result.error("更新订阅失败");
            }
        } catch (Exception e) {
            return Result.error("更新订阅异常: " + e.getMessage());
        }
    }
    
    /**
     * 删除订阅
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        try {
            // 获取当前登录用户ID
            Long userId = getCurrentUserId();
            if (userId == null) {
                return Result.error("未登录");
            }
            
            // 查询订阅信息
            AlertSubscription subscription = alertSubscriptionService.getSubscriptionById(id);
            if (subscription == null) {
                return Result.error("订阅不存在");
            }
            
            // 验证是否为当前用户的订阅，管理员除外
            String userRole = getCurrentUserRole();
            if (!subscription.getUserId().equals(userId) && !"ADMIN".equals(userRole)) {
                return Result.error("无权限删除此订阅");
            }
            
            boolean success = alertSubscriptionService.deleteSubscription(id);
            
            if (success) {
                return Result.success();
            } else {
                return Result.error("删除订阅失败");
            }
        } catch (Exception e) {
            return Result.error("删除订阅异常: " + e.getMessage());
        }
    }
    
    /**
     * 获取当前用户的订阅
     */
    @GetMapping("/current")
    public Result<?> getCurrentUserSubscription() {
        try {
            // 获取当前登录用户ID
            Long userId = getCurrentUserId();
            if (userId == null) {
                return Result.error("未登录");
            }
            
            AlertSubscription subscription = alertSubscriptionService.getUserSubscription(userId);
            return Result.success(subscription);
        } catch (Exception e) {
            return Result.error("获取订阅异常: " + e.getMessage());
        }
    }
    
    /**
     * 分页查询订阅
     */
    @GetMapping
    public Result<?> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size) {
        try {
            // 获取当前登录用户ID和角色
            Long userId = getCurrentUserId();
            String userRole = getCurrentUserRole();
            
            if (userId == null) {
                return Result.error("未登录");
            }
            
            Page<AlertSubscription> page = new Page<>(current, size);
            IPage<AlertSubscription> pageData;
            
            // 管理员可以查看所有订阅，其他用户只能查看自己的
            if ("ADMIN".equals(userRole)) {
                pageData = alertSubscriptionService.getSubscriptionPage(page, null);
            } else {
                pageData = alertSubscriptionService.getSubscriptionPage(page, userId);
            }
            
            return Result.success(pageData);
        } catch (Exception e) {
            return Result.error("查询订阅异常: " + e.getMessage());
        }
    }
    
    /**
     * 根据ID获取订阅
     */
    @GetMapping("/{id}")
    public Result<?> getById(@PathVariable Long id) {
        try {
            // 获取当前登录用户ID
            Long userId = getCurrentUserId();
            String userRole = getCurrentUserRole();
            
            if (userId == null) {
                return Result.error("未登录");
            }
            
            AlertSubscription subscription = alertSubscriptionService.getSubscriptionById(id);
            
            if (subscription == null) {
                return Result.error("订阅不存在");
            }
            
            // 验证是否为当前用户的订阅，管理员除外
            if (!subscription.getUserId().equals(userId) && !"ADMIN".equals(userRole)) {
                return Result.error("无权限查看此订阅");
            }
            
            return Result.success(subscription);
        } catch (Exception e) {
            return Result.error("获取订阅异常: " + e.getMessage());
        }
    }
    
    /**
     * 获取当前登录用户ID
     */
    private Long getCurrentUserId() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null) {
                System.out.println("获取当前用户ID: 认证对象为null");
                return null;
            }
            
            Object principal = authentication.getPrincipal();
            System.out.println("认证主体类型: " + (principal != null ? principal.getClass().getName() : "null"));
            
            if (principal instanceof User) {
                User user = (User) principal;
                System.out.println("当前用户: ID=" + user.getId() + ", 用户名=" + user.getUsername() + ", 角色=" + user.getRole());
                return user.getId();
            } else if (principal instanceof org.springframework.security.core.userdetails.User) {
                // Spring Security的默认User类
                org.springframework.security.core.userdetails.User securityUser = (org.springframework.security.core.userdetails.User) principal;
                System.out.println("Spring Security用户: " + securityUser.getUsername());
                
                // 通过用户名查询实际用户信息
                User user = userService.findByUsername(securityUser.getUsername());
                if (user != null) {
                    System.out.println("从数据库查找到用户: ID=" + user.getId() + ", 用户名=" + user.getUsername());
                    return user.getId();
                } else {
                    System.out.println("未找到用户: " + securityUser.getUsername());
                }
            } else if (principal instanceof String) {
                String username = (String) principal;
                System.out.println("认证主体是字符串: " + username);
                
                // 通过用户名查询用户
                User user = userService.findByUsername(username);
                if (user != null) {
                    System.out.println("从字符串用户名查找到用户: ID=" + user.getId());
                    return user.getId();
                }
            } else {
                System.out.println("无法识别的认证主体类型");
            }
        } catch (Exception e) {
            System.out.println("获取当前用户ID时发生异常: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * 获取当前登录用户角色
     */
    private String getCurrentUserRole() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null) {
                System.out.println("获取当前用户角色: 认证对象为null");
                return null;
            }
            
            Object principal = authentication.getPrincipal();
            System.out.println("认证主体类型: " + (principal != null ? principal.getClass().getName() : "null"));
            
            if (principal instanceof User) {
                User user = (User) principal;
                System.out.println("当前用户角色: " + user.getRole());
                return user.getRole();
            } else if (principal instanceof org.springframework.security.core.userdetails.User) {
                // Spring Security的默认User类
                org.springframework.security.core.userdetails.User securityUser = (org.springframework.security.core.userdetails.User) principal;
                System.out.println("Spring Security用户: " + securityUser.getUsername() + ", 权限: " + securityUser.getAuthorities());
                
                // 尝试从数据库查询用户角色
                User user = userService.findByUsername(securityUser.getUsername());
                if (user != null) {
                    System.out.println("从数据库查找到用户角色: " + user.getRole());
                    return user.getRole();
                }
                
                // 如果查询失败，从权限中提取角色
                return securityUser.getAuthorities().stream()
                        .findFirst()
                        .map(a -> a.getAuthority().replace("ROLE_", ""))
                        .orElse(null);
            } else if (principal instanceof String) {
                String username = (String) principal;
                System.out.println("认证主体是字符串: " + username);
                
                // 通过用户名查询用户角色
                User user = userService.findByUsername(username);
                if (user != null) {
                    System.out.println("从字符串用户名查找到用户角色: " + user.getRole());
                    return user.getRole();
                }
            } else {
                System.out.println("无法识别的认证主体类型");
            }
        } catch (Exception e) {
            System.out.println("获取当前用户角色时发生异常: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
} 