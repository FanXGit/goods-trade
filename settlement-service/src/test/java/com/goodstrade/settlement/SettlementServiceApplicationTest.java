package com.goodstrade.settlement;

import com.goodstrade.settlement.infrastructure.client.AccountClient;
import com.goodstrade.settlement.infrastructure.client.MerchantClient;
import com.goodstrade.settlement.infrastructure.client.OrderClient;
import com.goodstrade.settlement.infrastructure.persistence.SettlementDiscrepancyMapper;
import com.goodstrade.settlement.infrastructure.persistence.SettlementReportMapper;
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

@SpringBootTest(classes = SettlementServiceApplication.class)
@EnableAutoConfiguration(exclude = {
        DataSourceAutoConfiguration.class,
        FlywayAutoConfiguration.class,
        MybatisAutoConfiguration.class,
        RedisAutoConfiguration.class,
        FeignAutoConfiguration.class
})
@MockBean(SettlementReportMapper.class)
@MockBean(SettlementDiscrepancyMapper.class)
@MockBean(SqlSessionFactory.class)
@MockBean(StringRedisTemplate.class)
@MockBean(OrderClient.class)
@MockBean(AccountClient.class)
@MockBean(MerchantClient.class)
class SettlementServiceApplicationTest {

    @Test
    void contextLoads() {
    }
}
