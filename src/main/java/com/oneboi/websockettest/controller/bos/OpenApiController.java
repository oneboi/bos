package com.oneboi.websockettest.controller.bos;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oneboi.websockettest.context.AuthenticationContext;
import com.oneboi.websockettest.dto.RestResult;
import com.oneboi.websockettest.entity.OpenApi;
import com.oneboi.websockettest.service.bos.OpenApiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bos/open-api")
public class OpenApiController {

    @Autowired
    private OpenApiService openApiService;

    @GetMapping("/page")
    public RestResult page(@RequestParam(defaultValue = "1") long current,
                           @RequestParam(defaultValue = "10") long size,
                           @RequestParam(required = false) String keyword,
                           @RequestParam(required = false) Boolean enable) {
        LambdaQueryWrapper<OpenApi> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(OpenApi::getApiNo, keyword)
                    .or().like(OpenApi::getApiName, keyword)
                    .or().like(OpenApi::getApiPath, keyword));
        }
        if (enable != null) {
            wrapper.eq(OpenApi::getEnable, enable);
        }
        wrapper.orderByDesc(OpenApi::getFid);
        IPage<OpenApi> page = openApiService.page(new Page<>(current, size), wrapper);
        Map<String, Object> data = new HashMap<>();
        data.put("records", page.getRecords());
        data.put("total", page.getTotal());
        data.put("current", page.getCurrent());
        data.put("size", page.getSize());
        return RestResult.ok(data);
    }

    @GetMapping("/{fid}")
    public RestResult detail(@PathVariable Long fid) {
        OpenApi openApi = openApiService.getById(fid);
        if (openApi == null) {
            return RestResult.get(404, "开放接口不存在");
        }
        return RestResult.ok(openApi);
    }

    @PostMapping
    public RestResult create(@RequestBody OpenApi openApi) {
        String error = validate(openApi, null);
        if (error != null) {
            return RestResult.get(400, error);
        }
        openApi.setFid(null);
        openApi.setCreator(AuthenticationContext.getUserId());
        openApi.setCreateTime(LocalDateTime.now());
        openApi.setLastEditor(null);
        openApi.setLastEditTime(null);
        if (openApi.getApiAuth() == null) {
            openApi.setApiAuth(false);
        }
        if (openApi.getEnable() == null) {
            openApi.setEnable(false);
        }
        boolean saved = openApiService.save(openApi);
        return saved ? RestResult.ok(openApi) : RestResult.get(500, "新增失败");
    }

    @PutMapping
    public RestResult update(@RequestBody OpenApi openApi) {
        if (openApi.getFid() == null) {
            return RestResult.get(400, "主键不能为空");
        }
        OpenApi existing = openApiService.getById(openApi.getFid());
        if (existing == null) {
            return RestResult.get(404, "开放接口不存在");
        }
        String error = validate(openApi, openApi.getFid());
        if (error != null) {
            return RestResult.get(400, error);
        }
        existing.setApiNo(openApi.getApiNo());
        existing.setApiName(openApi.getApiName());
        existing.setApiPath(openApi.getApiPath());
        existing.setApiMethod(openApi.getApiMethod());
        existing.setApiDesc(openApi.getApiDesc());
        existing.setApiResultExp(openApi.getApiResultExp());
        existing.setApiAuth(openApi.getApiAuth() != null && openApi.getApiAuth());
        existing.setApiSign(openApi.getApiSign());
        existing.setApiSignedField(openApi.getApiSignedField());
        existing.setApiVerifyFields(openApi.getApiVerifyFields());
        existing.setApiAppIdField(openApi.getApiAppIdField());
        existing.setApiTimestampField(openApi.getApiTimestampField());
        existing.setApiBizContent(openApi.getApiBizContent());
        existing.setHandlerType(openApi.getHandlerType());
        existing.setHandlerMark(openApi.getHandlerMark());
        existing.setEnable(openApi.getEnable() != null && openApi.getEnable());
        existing.setApiDataMake(openApi.getApiDataMake());
        existing.setApiEncipher(openApi.getApiEncipher());
        existing.setApiEncipherField(openApi.getApiEncipherField());
        existing.setAppEncipherField(openApi.getAppEncipherField());
        existing.setAppEncipherDatal(openApi.getAppEncipherDatal());
        existing.setAppEncipherHeader(openApi.getAppEncipherHeader());
        existing.setLastEditor(AuthenticationContext.getUserId());
        existing.setLastEditTime(LocalDateTime.now());
        boolean updated = openApiService.updateById(existing);
        return updated ? RestResult.ok(existing) : RestResult.get(500, "修改失败");
    }

    @DeleteMapping("/{fid}")
    public RestResult delete(@PathVariable Long fid) {
        boolean removed = openApiService.removeById(fid);
        return removed ? RestResult.ok() : RestResult.get(404, "开放接口不存在");
    }

    @DeleteMapping("/batch")
    public RestResult batchDelete(@RequestBody List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return RestResult.get(400, "请选择要删除的数据");
        }
        boolean removed = openApiService.removeByIds(ids);
        return removed ? RestResult.ok() : RestResult.get(500, "批量删除失败");
    }

    private String validate(OpenApi openApi, Long excludeFid) {
        if (!StringUtils.hasText(openApi.getApiNo())) {
            return "接口编码不能为空";
        }
        if (!StringUtils.hasText(openApi.getApiName())) {
            return "接口名称不能为空";
        }
        if (!StringUtils.hasText(openApi.getApiPath())) {
            return "接口Path不能为空";
        }
        long noCount = openApiService.count(new LambdaQueryWrapper<OpenApi>()
                .eq(OpenApi::getApiNo, openApi.getApiNo())
                .ne(excludeFid != null, OpenApi::getFid, excludeFid));
        if (noCount > 0) {
            return "接口编码已存在";
        }
        long pathCount = openApiService.count(new LambdaQueryWrapper<OpenApi>()
                .eq(OpenApi::getApiPath, openApi.getApiPath())
                .ne(excludeFid != null, OpenApi::getFid, excludeFid));
        if (pathCount > 0) {
            return "接口Path已存在";
        }
        return null;
    }
}
