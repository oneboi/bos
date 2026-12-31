package com.oneboi.websockettest.mapper.sys;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oneboi.websockettest.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {

}
