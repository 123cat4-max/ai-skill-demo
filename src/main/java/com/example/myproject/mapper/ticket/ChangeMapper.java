package com.example.myproject.mapper.ticket;


import com.example.myproject.domain.ticket.Change;
import org.springframework.stereotype.Repository;
import tk.mybatis.mapper.common.Mapper;
import tk.mybatis.mapper.common.MySqlMapper;

@Repository
public interface ChangeMapper extends Mapper<Change>, MySqlMapper<Change> {
}
