package com.oneboi.websockettest.factory;

import com.oneboi.websockettest.entity.User;
import com.oneboi.websockettest.service.RedisService;
import org.redisson.api.RBucket;
import org.redisson.api.RTopic;
import org.redisson.api.listener.MessageListener;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class RedisFactory extends RedisService {
    private static class Holder {
        private static final RedisFactory INSTANCE = new RedisFactory();
    }

    private RedisFactory() {
        super();
    }

    public static RedisFactory getInstance() {
        return Holder.INSTANCE;
    }

//    public void setModel(String key, DynamicModel value, Long timeout) {
//        Map map = value.toMap();
//        String modelName = value.getModelName();
//        Map<String, Object> obj = new HashMap<>();
//        obj.put("map", map);
//        obj.put("modelName", modelName);
//        RBucket<Map> bucket = redissonClient.getBucket(key);
//        if (timeout != null && timeout > 0) {
//            bucket.set(obj, timeout, TimeUnit.SECONDS);
//        } else {
//            bucket.set(obj);
//        }
//    }

        public void setModel(String key, User value, Long timeout) {
//        Map map = value.toMap();
//        String modelName = value.getModelName();
//        Map<String, Object> obj = new HashMap<>();
//        obj.put("map", map);
//        obj.put("modelName", modelName);
        RBucket<User> bucket = redissonClient.getBucket(key);
        if (timeout != null && timeout > 0) {
            bucket.set(value, timeout, TimeUnit.SECONDS);
        } else {
            bucket.set(value);
        }
    }

//    public DynamicModel getModel(String key) {
//        RBucket<Map> bucket = redissonClient.getBucket(key);
//        Map obj = bucket.get();
//        if (obj != null) {
//            DynamicModel model = DynamicModel.getInstance((String) obj.get("modelName"));
//            model.fromMap((Map) obj.get("map"));
//            return model;
//        }
//        return null;
//    }

    public User getModel(String key) {
        RBucket<User> bucket = redissonClient.getBucket(key);
        User obj = bucket.get();
        if (obj != null) {
//            DynamicModel model = DynamicModel.getInstance((String) obj.get("modelName"));
//            model.fromMap((Map) obj.get("map"));
//            return model;
            return obj;
        }
        return null;
    }

    public <T> long publishEvent(String topicName, T message) {
        RTopic topic = redissonClient.getTopic(topicName);
        return topic.publish(message);
    }

    public <T> int listenForEvents(String topicName, Class<T> type, MessageListener<T> listener) {
        // 获取 RTopic
        RTopic topic = redissonClient.getTopic(topicName);
        // 注册监听器
        return topic.addListener(type, listener);
    }
}
