package com.campus.sh.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.sh.entity.User;
import com.campus.sh.mapper.UserMapper;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class LocalUserDetailsService implements UserDetailsService {

    private final UserMapper userMapper;

    public LocalUserDetailsService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 先尝试根据手机号查询
        User user = userMapper.selectByPhone(username);
        if (user == null) {
            // 如果手机号查询失败，再尝试根据邮箱查询
            user = userMapper.selectByEmail(username);
            if (user == null) {
                throw new UsernameNotFoundException("用户不存在");
            }
        }
        return new LoginUser(user);
    }
}
