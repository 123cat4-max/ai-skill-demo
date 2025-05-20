package com.example.myproject.mapper.ticket;


import com.example.myproject.domain.ticket.Ticket;
import org.springframework.stereotype.Repository;
import tk.mybatis.mapper.common.Mapper;
import tk.mybatis.mapper.common.MySqlMapper;

@Repository
public interface TicketMapper extends Mapper<Ticket>, MySqlMapper<Ticket> {
}
