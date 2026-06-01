package com.goodstrade.user.infrastructure.persistence;

import com.goodstrade.user.domain.model.User;
import org.apache.ibatis.annotations.*;

@Mapper
public interface UserMapper {

    @Insert("INSERT INTO users (username, created_at) VALUES (#{username}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(User user);

    @Select("SELECT id, username, created_at AS createdAt FROM users WHERE id = #{id}")
    User findById(Long id);
}
