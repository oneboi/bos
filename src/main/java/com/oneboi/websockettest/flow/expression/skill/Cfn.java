package com.oneboi.websockettest.flow.expression.skill;

import com.resolution.bos.utils.IsUtil;
import com.resolution.dev.fun.CustomFunctionFactory;
import com.resolution.dev.fun.Fun;
import com.resolution.domain.DynamicModel;
import com.resolution.domain.QueryHelper;
import com.resolution.iscb.flow.business.entity.Flow;
import org.apache.commons.jexl3.JexlException;
import org.apache.commons.jexl3.introspection.JexlMethod;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2025/2/20 上午9:04
 * @description
 */
@Component
public class Cfn implements JexlMethod {
    @Override
    public Class<?> getReturnType() {
        return Object.class;
    }

    @Override
    public Object invoke(Object o, Object... objects) {
        if (objects.length == 0 || IsUtil.isEmpty(objects[0])) {
            throw new RuntimeException("自定义方法名不能为空");
        }
        if (objects.length == 1)
            return exec(objects[0].toString());
        Object[] args = Arrays.copyOfRange(objects, 1, objects.length);
        return exec(objects[0].toString(), args);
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

    public static Object exec(String funNo, Object... params) {
        DynamicModel model = getFun(funNo);
        Fun fun = CustomFunctionFactory.getInstance().loadNewInstance(Fun.class, model.getString("fun_code"), model.getString("fun_mark"));
        try {
            return fun.run(params);
        } catch (Exception e) {
            throw new RuntimeException(String.format("执行自定函数：[%s]失败：%s", funNo, e.getMessage()));
        }
    }

    public static Object exec2(Flow flow, String funNo, Object... params) {
        DynamicModel model = getFun(funNo);
        Fun fun = CustomFunctionFactory.getInstance().loadNewInstance(Fun.class, model.getString("fun_code"), model.getString("fun_mark"));
        fun.funs = flow.getFuns();
        try {
            return fun.run(params);
        } catch (Exception e) {
            throw new RuntimeException(String.format("执行自定函数：[%s]失败：%s", funNo, e.getMessage()));
        }
    }

    public static DynamicModel getFun(String funNo) {
        DynamicModel model = QueryHelper.findFirst("baseFun", "fun_no=?", funNo);
        if (model == null) {
            throw new RuntimeException(String.format("自定义方法名：[%s]不能存在", funNo));
        }
        return model;
    }
}
