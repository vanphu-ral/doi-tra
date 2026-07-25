package com.mycompany.myapp.config;

import graphql.language.StringValue;
import graphql.scalars.ExtendedScalars;
import graphql.schema.Coercing;
import graphql.schema.CoercingParseLiteralException;
import graphql.schema.CoercingParseValueException;
import graphql.schema.CoercingSerializeException;
import graphql.schema.GraphQLScalarType;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.time.format.DateTimeParseException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GraphQLConfig {

    @Bean
    public GraphQLScalarType longScalar() {
        return ExtendedScalars.GraphQLLong;
    }

    @Bean
    public GraphQLScalarType dateTimeScalar() {
        return GraphQLScalarType
            .newScalar()
            .name("DateTime")
            .description("DateTime scalar (Instant / ZonedDateTime / String)")
            .coercing(
                new Coercing<Object, String>() {
                    @Override
                    public String serialize(Object dataFetcherResult) throws CoercingSerializeException {
                        if (dataFetcherResult == null) {
                            return null;
                        }
                        if (dataFetcherResult instanceof Instant) {
                            return ((Instant) dataFetcherResult).toString();
                        }
                        if (dataFetcherResult instanceof ZonedDateTime) {
                            return ((ZonedDateTime) dataFetcherResult).toString();
                        }
                        if (dataFetcherResult instanceof OffsetDateTime) {
                            return ((OffsetDateTime) dataFetcherResult).toString();
                        }
                        return dataFetcherResult.toString();
                    }

                    @Override
                    public Object parseValue(Object input) throws CoercingParseValueException {
                        if (input == null) {
                            return null;
                        }
                        return parseDateTime(input.toString());
                    }

                    @Override
                    public Object parseLiteral(Object input) throws CoercingParseLiteralException {
                        if (input instanceof StringValue) {
                            return parseDateTime(((StringValue) input).getValue());
                        }
                        throw new CoercingParseLiteralException("DateTime literal must be a string");
                    }

                    private Object parseDateTime(String value) {
                        try {
                            return Instant.parse(value);
                        } catch (DateTimeParseException ignored) {
                            // fall through
                        }
                        try {
                            return ZonedDateTime.parse(value);
                        } catch (DateTimeParseException ignored) {
                            // fall through
                        }
                        try {
                            return OffsetDateTime.parse(value);
                        } catch (DateTimeParseException e) {
                            throw new CoercingParseValueException("Invalid DateTime: " + value, e);
                        }
                    }
                }
            )
            .build();
    }
}
