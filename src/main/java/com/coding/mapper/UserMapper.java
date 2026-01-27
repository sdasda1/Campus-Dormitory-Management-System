package com.coding.mapper;

import com.coding.entity.User;
import tk.mybatis.mapper.common.Mapper;
import org.springframework.stereotype.Repository;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * <p>
 * 用户表 Mapper 接口
 * </p>
 *
 * @author roma@guanweiming.com
 * @since 2025-11-02
 */
@Repository
public interface UserMapper extends Mapper<User> {

    /**
     * 根据多个角色查询用户
     */
    List<User> selectByRoleIn(@Param("roles") List<Integer> roles, @Param("status") Integer status);
}
