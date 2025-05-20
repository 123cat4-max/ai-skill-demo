package com.example.myproject.mapper.ticket;


import com.example.myproject.domain.ticket.Refund;
import org.springframework.stereotype.Repository;
import tk.mybatis.mapper.common.Mapper;
import tk.mybatis.mapper.common.MySqlMapper;

@Repository
public interface RefundMapper extends Mapper<Refund>, MySqlMapper<Refund> {
}
