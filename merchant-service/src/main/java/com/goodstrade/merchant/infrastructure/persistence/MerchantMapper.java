package com.goodstrade.merchant.infrastructure.persistence;

import com.goodstrade.merchant.domain.model.Merchant;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface MerchantMapper {

    @Insert("INSERT INTO merchants (name, created_at) VALUES (#{name}, #{createdAt})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Merchant merchant);

    @Select("SELECT id, name, created_at AS createdAt FROM merchants WHERE id = #{id}")
    Merchant findById(Long id);

    @Select("SELECT id FROM merchants")
    List<Long> findAllIds();
}
