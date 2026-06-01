package com.goodstrade.order;

import com.goodstrade.order.infrastructure.client.AccountClient;
import com.goodstrade.order.infrastructure.client.CatalogInventoryClient;
import com.goodstrade.order.infrastructure.persistence.OrderMapper;
import org.apache.ibatis.session.SqlSessionFactory;
import org.junit.jupiter.api.Test;
import org.mybatis.spring.boot.autoconfigure.MybatisAutoConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.cloud.openfeign.FeignAutoConfiguration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest(classes = OrderServiceApplication.class)
@TestPropertySource(properties = {
        "spring.cloud.inetutils.enabled=false",
        "spring.cloud.discovery.enabled=false"
})
@EnableAutoConfiguration(exclude = {
        DataSourceAutoConfiguration.class,
        FlywayAutoConfiguration.class,
        MybatisAutoConfiguration.class,
        RedisAutoConfiguration.class,
        FeignAutoConfiguration.class
})
@MockBean(OrderMapper.class)
@MockBean(SqlSessionFactory.class)
@MockBean(StringRedisTemplate.class)
@MockBean(CatalogInventoryClient.class)
@MockBean(AccountClient.class)
class OrderServiceApplicationTest {

    @Test
    void contextLoads() {
    }
}
