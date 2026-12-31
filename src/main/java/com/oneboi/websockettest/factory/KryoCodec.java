package com.oneboi.websockettest.factory;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufInputStream;
import io.netty.buffer.ByteBufOutputStream;
import org.redisson.client.codec.Codec;
import org.redisson.client.protocol.Decoder;
import org.redisson.client.protocol.Encoder;

/**
 * @author lofzefjg
 * @version 1.0
 * @date 2025/4/15 下午1:25
 * @description Kryo序列化编解码器
 */
public class KryoCodec implements Codec {

    public static final KryoCodec INSTANCE;
    static {
        INSTANCE = new KryoCodec(RedissonClientFactory.class.getClassLoader());
    }
    private final ClassLoader classLoader;

    public KryoCodec(ClassLoader classLoader) {
        this.classLoader = classLoader;
    }
    private Kryo getKryo() {
        Kryo kryo = new Kryo();
        kryo.setClassLoader(classLoader);
        kryo.setRegistrationRequired(false);
        return kryo;
    }
    @Override
    public Decoder<Object> getMapValueDecoder() {
        return (buf, state) -> {
//            String decodedString = buf.toString(StandardCharsets.UTF_8);
//            System.out.println("decodedString:" + decodedString);
            try (ByteBufInputStream bis = new ByteBufInputStream(buf);
                 Input input = new Input(bis)) {
                return getKryo().readClassAndObject(input);
            } catch (Exception e) {
//                String _decodedString = buf.toString(StandardCharsets.UTF_8);
//                System.out.println(_decodedString);
                throw new RuntimeException(e);
            }
        };
    }

    @Override
    public Encoder getMapValueEncoder() {
        return in -> {
            ByteBuf out = io.netty.buffer.Unpooled.buffer();
            try (ByteBufOutputStream bos = new ByteBufOutputStream(out);
                 Output output = new Output(bos)) {
                getKryo().writeClassAndObject(output, in);
                output.flush();
                return out;
            } catch (Exception e) {
//                String decodedString = out.toString(StandardCharsets.UTF_8);
//                System.out.println(decodedString
                throw new RuntimeException(e);
            }
        };
    }

    @Override
    public Decoder<Object> getMapKeyDecoder() {
        return getMapValueDecoder();
    }

    @Override
    public Encoder getMapKeyEncoder() {
        return getMapValueEncoder();
    }

    @Override
    public Decoder<Object> getValueDecoder() {
        return getMapValueDecoder();
    }

    @Override
    public Encoder getValueEncoder() {
        return getMapValueEncoder();
    }

    @Override
    public ClassLoader getClassLoader() {
        return classLoader;
    }
}
