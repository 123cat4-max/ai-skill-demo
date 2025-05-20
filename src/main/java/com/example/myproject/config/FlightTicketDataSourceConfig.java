package com.example.myproject.config;

import com.alibaba.druid.pool.DruidDataSource;
import com.alibaba.druid.spring.boot.autoconfigure.DruidDataSourceBuilder;
import com.example.myproject.exception.ShelfException;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.session.SqlSessionFactory;
import org.mybatis.spring.SqlSessionFactoryBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import tk.mybatis.spring.annotation.MapperScan;

import javax.sql.DataSource;

@Configuration
@MapperScan(basePackages = "com.example.myproject.mapper.ticket", sqlSessionFactoryRef = "testTicketSqlSessionFactory")
@Slf4j
public class FlightTicketDataSourceConfig {
    static final String MYBATIS_CONFIG = "config/mybatis-config.xml";
    static final String MAPPER_LOCATION = "classpath*:mapper/ticket/*.xml";

//    @Autowired
//    private DataSource testTicketDataSource;
//
//    @Bean(name = "testTicketDataSource", initMethod = "init", destroyMethod = "close")
//    @ConfigurationProperties(prefix = "spring.datasource.test-ticket")
//    public DruidDataSource supplierDataSource() {
//        return DruidDataSourceBuilder.create().build();
//    }


    @Bean(name = "testTicketSqlSessionFactory")
    public SqlSessionFactory airTicketSqlSessionFactory(@Qualifier("testTicketDataSource") DataSource airBasicDataSource) {
        final SqlSessionFactoryBean sessionFactory = new SqlSessionFactoryBean();
        sessionFactory.setDataSource(airBasicDataSource);
        try {
            sessionFactory.setMapperLocations(new PathMatchingResourcePatternResolver().getResources(MAPPER_LOCATION));
            /** 设置mybatis configuration 扫描路径 */
            sessionFactory.setConfigLocation(new ClassPathResource(MYBATIS_CONFIG));
            return sessionFactory.getObject();
        } catch (Exception e) {
            log.error("{}", e);
            throw new ShelfException(-1, "初始化数据库加载信息错误");
        }
    }

    @Bean(name = "ticketJegotripTransactionManager")
    public DataSourceTransactionManager ticketJegotripTransactionManager(@Qualifier("testTicketDataSource") DataSource airBasicDataSource) {
        return new DataSourceTransactionManager(airBasicDataSource);
    }

}
