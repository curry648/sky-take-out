package com.sky.mapper;

import com.sky.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper {

    /**
     * 根据openid查询用户
     * @param openid
     * @return
     */
    @Select("select * from user where openid = #{openid}")
    User getByOpenid(String openid);

    @Select("select * from `user` where id = #{userId}")
    User getById(@Param("userId") Long userId);

    @Select("select id from `user` where id = #{userId} for update")
    Long lockById(@Param("userId") Long userId);

    /**
     * 插入数据
     * @param user
     */
    void insert(User user);
}
