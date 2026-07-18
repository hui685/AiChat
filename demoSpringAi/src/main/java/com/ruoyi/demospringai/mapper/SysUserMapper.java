package com.ruoyi.demospringai.mapper;

import com.ruoyi.demospringai.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SysUserMapper {

    SysUser selectUserByUsername(@Param("username") String username);

    SysUser selectUserById(@Param("id") Long id);

    int insertUser(SysUser user);
}