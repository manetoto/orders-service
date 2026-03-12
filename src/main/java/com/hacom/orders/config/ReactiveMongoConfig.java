package com.hacom.orders.config;

import com.mongodb.reactivestreams.client.MongoClient;
import com.mongodb.reactivestreams.client.MongoClients;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.convert.WritingConverter;
import org.springframework.data.mongodb.config.AbstractReactiveMongoConfiguration;
import org.springframework.data.mongodb.core.convert.MongoCustomConversions;
import org.springframework.data.mongodb.repository.config.EnableReactiveMongoRepositories;

/**
 * @author Jose Manuel Gonzalez Quillo
 * @version 1.0
 * @since 2024-03-11
 * @package com.hacom.orders.config
 * @class ReactiveMongoConfig
 */
@Configuration
@EnableReactiveMongoRepositories(basePackages = "com.hacom.orders.repository")
public class ReactiveMongoConfig extends AbstractReactiveMongoConfiguration {

    private final AppProperties appProperties;

    public ReactiveMongoConfig(AppProperties appProperties) {
        this.appProperties = appProperties;
    }

    @Override
    protected String getDatabaseName() {
        return appProperties.getMongodb().getDatabase();
    }

    @Override
    public MongoClient reactiveMongoClient() {
        return MongoClients.create(appProperties.getMongodb().getUri());
    }

    @Override
    protected boolean autoIndexCreation() {
        return true;
    }

    @Override
    public MongoCustomConversions customConversions() {
        return new MongoCustomConversions(List.of(
                new OffsetDateTimeWriteConverter(),
                new OffsetDateTimeReadConverter()
        ));
    }

    @WritingConverter
    private static class OffsetDateTimeWriteConverter implements Converter<OffsetDateTime, Date> {
        @Override
        public Date convert(OffsetDateTime source) {
            if (source == null) {
                return null;
            }
            return Date.from(source.toInstant());
        }
    }

    @ReadingConverter
    private static class OffsetDateTimeReadConverter implements Converter<Date, OffsetDateTime> {
        @Override
        public OffsetDateTime convert(Date source) {
            if (source == null) {
                return null;
            }
            return OffsetDateTime.ofInstant(source.toInstant(), ZoneOffset.UTC);
        }
    }
}
