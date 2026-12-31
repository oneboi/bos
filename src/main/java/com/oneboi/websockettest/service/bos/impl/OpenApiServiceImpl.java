package com.oneboi.websockettest.service.bos.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.oneboi.websockettest.entity.OpenApi;
import com.oneboi.websockettest.mapper.bos.OpenApiMapper;
import com.oneboi.websockettest.service.bos.OpenApiService;
import org.springframework.stereotype.Service;

/**
 * 开放接口配置服务实现。
 */
@Service
public class OpenApiServiceImpl extends ServiceImpl<OpenApiMapper, OpenApi>
        implements OpenApiService {
}
