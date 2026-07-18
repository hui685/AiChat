package com.ruoyi.demospringai.mapper;

import com.ruoyi.demospringai.entity.SysAdmin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

@Mapper
public interface SysAdminMapper {

    SysAdmin selectAdminByUsername(@Param("username") String username);

    int updateLastLogin(@Param("id") Long id, @Param("lastLoginTime") LocalDateTime lastLoginTime, @Param("lastLoginIp") String lastLoginIp);
}