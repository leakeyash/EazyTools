package com.henry.tools.config;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.module.SimpleModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Configuration
public class JacksonConfig {
    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();

        // 配置Double序列化
        objectMapper.configOverride(Double.class)
                .setFormat(JsonFormat.Value.forShape(JsonFormat.Shape.NUMBER));

        // 注册自定义序列化器
        SimpleModule module = new SimpleModule();
        module.addSerializer(Double.class, new DoubleSerializer());
        module.addSerializer(double.class, new DoubleSerializer());
        objectMapper.registerModule(module);

        return objectMapper;
    }

    // 自定义Double序列化器
    public static class DoubleSerializer extends JsonSerializer<Double> {
        @Override
        public void serialize(Double value, JsonGenerator gen, SerializerProvider provider)
                throws IOException {
            if (value == null) {
                gen.writeNull();
            } else {
                // 保留2位小数，四舍五入
                BigDecimal bd = BigDecimal.valueOf(value);
                bd = bd.setScale(2, RoundingMode.HALF_UP);
                gen.writeNumber(bd);
            }
        }
    }
}
