package com.oneboi.websockettest.flow.expression.skill;

import cn.hutool.extra.spring.SpringUtil;
import com.resolution.bos.base.core.lock.ILockService;
import org.apache.commons.jexl3.JexlException;
import org.apache.commons.jexl3.introspection.JexlMethod;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2024/12/1 19:52
 * @description
 */
@Component
public class Lock implements JexlMethod {

    @Override
    public Class<?> getReturnType() {
        return null;
    }

    @Override
    public Object invoke(Object o, Object... objects) throws Exception {
        if (objects.length  >= 3) {
            return exec(objects[0], (int)objects[1], (int)objects[2]);
        } else if (objects.length  == 2) {
            return exec(objects[0], (int)objects[1]);
        }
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

    /**
     * 获取锁，等待1秒，锁持无限时持有
     * @param key 锁key
     * @return
     */
    public static boolean exec(Object key) {
        ILockService lockService = SpringUtil.getBean(ILockService.class);
        int leaseTime =  (3600 * 24 * 7); //锁的有效期: 默认7天
        var result = lockService.acquireLock(key.toString(), 1, leaseTime, TimeUnit.SECONDS);
        return result;
    }

    public static boolean exec(Object key, long waitTime) {
        ILockService lockService = SpringUtil.getBean(ILockService.class);
        return lockService.acquireLock(key.toString(),  waitTime, 10 * 60 * 1000, TimeUnit.MILLISECONDS);
    }

    public static boolean exec(Object key, long waitTime, long leaseTime) {
        ILockService lockService = SpringUtil.getBean(ILockService.class);
        return lockService.acquireLock(key.toString(),  waitTime, leaseTime, TimeUnit.MILLISECONDS);
    }
}