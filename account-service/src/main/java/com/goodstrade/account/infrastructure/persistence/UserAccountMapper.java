package com.goodstrade.account.infrastructure.persistence;

import com.goodstrade.account.domain.model.UserAccount;
import org.apache.ibatis.annotations.*;

@Mapper
public interface UserAccountMapper {

    @Insert("INSERT INTO user_accounts (user_id, balance, version) VALUES (#{userId}, #{balance}, #{version})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(UserAccount account);

    @Select("SELECT id, user_id AS userId, balance, version FROM user_accounts WHERE user_id = #{userId}")
    UserAccount findByUserId(Long userId);

    @Update("UPDATE user_accounts SET balance = #{balance}, version = version + 1 WHERE id = #{id} AND version = #{version}")
    int updateBalance(UserAccount account);
}
