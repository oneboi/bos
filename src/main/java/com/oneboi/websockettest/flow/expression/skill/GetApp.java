package com.oneboi.websockettest.flow.expression.skill;

import com.resolution.domain.DynamicModel;
import com.resolution.domain.QueryHelper;
import org.apache.commons.jexl3.JexlException;
import org.apache.commons.jexl3.introspection.JexlMethod;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import static com.resolution.bos.utils.IsUtil.isEmpty;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2024/11/23 10:40
 * @description
 */
@Component
public class GetApp implements JexlMethod {
    @Override
    public Class<?> getReturnType() {
        return String.class;
    }

    @Autowired
    private Environment environment;
    @Override
    public Object invoke(Object o, Object... objects) {
        return exec(objects[0]);
    }

    @Override
    public boolean isCacheable() {
        return false;
    }

    @Override
    public boolean tryFailed(Object o) {
        return false;
    }

    @Override
    public Object tryInvoke(String s, Object o, Object... objects) throws JexlException.TryFailed {
        return null;
    }

    public static DynamicModel exec(Object appNo) {
        isEmpty(appNo,"获取应用信息时应用编码不能为空");
        DynamicModel model = QueryHelper.findFirst("baseApps", "app_no = ?", appNo);
        isEmpty(model, "未找到应用信息时应用编码：" + appNo);
        return model;
    }
}
