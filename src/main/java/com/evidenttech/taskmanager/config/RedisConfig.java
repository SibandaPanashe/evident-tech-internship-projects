package com.evidenttech.taskmanager.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {
    /**
     * Creates a custom ObjectMapper for JSON serialization in Redis.
     * This one is specifically configured to handle Java 8+ Time types (like LocalDate).
     */
    @Bean
    public ObjectMapper redisObjectMapper() {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule()); // Support for LocalDate, etc.
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS); // Write dates as ISO strings
        return objectMapper;
    }

    /**
     * Creates a custom RedisCacheConfiguration.
     * This configures the cache to use JSON serialization for values
     * and sets a default Time-To-Live (TTL) from application.properties.
     */
    @Bean
    public RedisCacheConfiguration cacheConfiguration(ObjectMapper redisObjectMapper) {
        // Get the default TTL from application.properties
        // Note: The property is spring.cache.redis.time-to-live
        // We'll re-use the default config which reads this, but set serialization.

        return RedisCacheConfiguration.defaultCacheConfig()
                // Set the default TTL (this will be picked up from application.properties)
                // .entryTtl(Duration.ofMinutes(60)) // Can be set here or via properties
                // Use String serializer for keys
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                // Use JSON serializer for values, using our custom ObjectMapper
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer(new GenericJackson2JsonRedisSerializer(redisObjectMapper)))
                // Disable caching of null values
                .disableCachingNullValues();
    }

    /**
     * Creates the main CacheManager bean.
     * This manager will use the custom RedisCacheConfiguration.
     */
    @Bean
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory, RedisCacheConfiguration cacheConfiguration) {
        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(cacheConfiguration)
                .build();
    }
}
