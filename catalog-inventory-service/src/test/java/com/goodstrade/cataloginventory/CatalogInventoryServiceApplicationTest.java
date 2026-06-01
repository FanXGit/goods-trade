package com.goodstrade.cataloginventory;

import com.goodstrade.cataloginventory.infrastructure.persistence.InventoryMapper;
import com.goodstrade.cataloginventory.infrastructure.persistence.ProductMapper;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.boot.autoconfigure.MybatisAutoConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.redis.core.StringRedisTemplate;

@SpringBootTest(classes = CatalogInventoryServiceApplication.class)
@EnableAutoConfiguration(exclude = {
        DataSourceAutoConfiguration.class,
        FlywayAutoConfiguration.class,
        MybatisAutoConfiguration.class,
        RedisAutoConfiguration.class
})
@MockBean(ProductMapper.class)
@MockBean(InventoryMapper.class)
@MockBean(SqlSessionFactory.class)
@MockBean(StringRedisTemplate.class)
class CatalogInventoryServiceApplicationTest {

    @Test
    void contextLoads() {
    }
}
