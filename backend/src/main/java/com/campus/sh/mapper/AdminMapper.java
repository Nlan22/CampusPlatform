package com.campus.sh.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.sh.entity.Admin;
import org.apache.ibatis.annotations.Param;

public interface AdminMapper extends BaseMapper<Admin> {
    
    /**
     * 根据用户名查询管理员
     * @param username 用户名
     * @return 管理员信息
     */
    Admin selectByUsername(@Param("username") String username);
}
