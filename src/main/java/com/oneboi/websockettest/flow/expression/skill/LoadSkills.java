package com.oneboi.websockettest.flow.expression.skill;

import cn.hutool.extra.spring.SpringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.jexl3.introspection.JexlMethod;
import org.reflections.Reflections;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/**
 * @author lofzefjg
 * @date 2024/11/23 10:12
 * @lastDate 2026/08/12 17:15
 * @version 1.1
 * @description
 */
@Slf4j
public class LoadSkills {
    private static volatile Map<String, Object> skills;
    public static Map<String, Object> getAll() {
        if (skills == null) { // 第一重检查
            synchronized (LoadSkills.class) {
                if (skills == null) { // 第二重检查
                    skills = _getAll(); // 初始化
                }
            }
        }
        return skills;
    }

    private static Map<String, Object> _getAll() {
        HashMap<String, Object> map = new HashMap<>();

        String packageName = LoadSkills.class.getPackage().getName();

        Reflections reflections = new Reflections(packageName);

        Set<Class<? extends JexlMethod>> classes = reflections.getSubTypesOf(JexlMethod.class);

        for (Class<? extends JexlMethod> clazz : classes) {
            String className = clazz.getSimpleName();
            log.debug("className：" + className);
            String instanceName = Character.toLowerCase(className.charAt(0)) + className.substring(1);
            try {
                map.put(instanceName, SpringUtil.getBean(clazz));
            } catch (Exception e) {
                log.debug("未获取到 Spring Bean {}: {}", className, e.getMessage());
            }
        }
        return map;
    }
}
