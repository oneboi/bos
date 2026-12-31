package com.oneboi.websockettest.mapper.bos;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.oneboi.websockettest.entity.OpenApi;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface OpenApiMapper extends BaseMapper<OpenApi> {

    /**
     * 根据请求路径查询已启用的开放接口。
     *
     * @param url 请求 URI，对应 bos_open_apis.api_path
     * @return 匹配的开放接口配置，不存在或未启用时返回 null
     */
    @Select("SELECT * FROM bos_open_apis WHERE api_path = #{url} AND enable = 1 LIMIT 1")
    OpenApi queryByUrl(@Param("url") String url);
}
