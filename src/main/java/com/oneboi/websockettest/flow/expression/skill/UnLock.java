package com.oneboi.websockettest.flow.expression.skill;

import cn.hutool.extra.spring.SpringUtil;
import com.resolution.bos.base.core.lock.ILockService;
import org.apache.commons.jexl3.JexlException;
import org.apache.commons.jexl3.introspection.JexlMethod;
import org.springframework.stereotype.Component;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2024/12/1 19:52
 * @description
 */
@Component
public class UnLock implements JexlMethod {
    @Override
    public Class<?> getReturnType() {
        return null;
    }

    @Override
    public Object invoke(Object o, Object... objects) throws Exception {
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

    public static boolean exec(Object key) {
        ILockService lockService = SpringUtil.getBean(ILockService.class);
        lockService.purgeLock(key.toString());
        return true;
    }
}