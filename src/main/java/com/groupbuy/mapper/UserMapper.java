package com.groupbuy.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.groupbuy.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 用户数据访问接口
 * 继承 BaseMapper 获得基础 CRUD 能力
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据用户名查询用户
     * @param username 用户名
     * @return 用户实体
     */
    @Select("SELECT * FROM t_user WHERE username = #{username} AND deleted = 0")
    User selectByUsername(@Param("username") String username);

    /**
     * 根据手机号查询用户
     * @param phone 手机号
     * @return 用户实体
     */
    @Select("SELECT * FROM t_user WHERE phone = #{phone} AND deleted = 0")
    User selectByPhone(@Param("phone") String phone);

    /**
     * 检查用户名是否已存在
     * @param username 用户名
     * @return 存在返回1，不存在返回0
     */
    @Select("SELECT COUNT(1) FROM t_user WHERE username = #{username} AND deleted = 0")
    int existsByUsername(@Param("username") String username);

    /**
     * 检查手机号是否已存在
     * @param phone 手机号
     * @return 存在返回1，不存在返回0
     */
    @Select("SELECT COUNT(1) FROM t_user WHERE phone = #{phone} AND deleted = 0")
    int existsByPhone(@Param("phone") String phone);
}
