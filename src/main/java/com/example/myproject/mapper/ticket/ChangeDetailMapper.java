package com.example.myproject.mapper.ticket;


import com.example.myproject.domain.ticket.ChangeDetail;
import org.springframework.stereotype.Repository;
import tk.mybatis.mapper.common.Mapper;
import tk.mybatis.mapper.common.MySqlMapper;

@Repository
public interface ChangeDetailMapper extends Mapper<ChangeDetail>, MySqlMapper<ChangeDetail> {
}
