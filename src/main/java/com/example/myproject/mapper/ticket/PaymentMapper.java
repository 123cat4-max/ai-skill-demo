package com.example.myproject.mapper.ticket;


import com.example.myproject.domain.ticket.Payment;
import org.springframework.stereotype.Repository;
import tk.mybatis.mapper.common.Mapper;
import tk.mybatis.mapper.common.MySqlMapper;

@Repository
public interface PaymentMapper extends Mapper<Payment>, MySqlMapper<Payment> {
}
