package com.simplesdental.product.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;

import static org.junit.jupiter.api.Assertions.*;

class JacksonConfigTest {

    @Test
    void testMappingJackson2HttpMessageConverterBean() {
        // Given
        JacksonConfig jacksonConfig = new JacksonConfig();

        // When
        MappingJackson2HttpMessageConverter converter = jacksonConfig.mappingJackson2HttpMessageConverter();

        // Then
        assertNotNull(converter);
        assertNotNull(converter.getObjectMapper());
    }

    @Test
    void testObjectMapperConfiguration() {
        // Given
        JacksonConfig jacksonConfig = new JacksonConfig();

        // When
        MappingJackson2HttpMessageConverter converter = jacksonConfig.mappingJackson2HttpMessageConverter();
        ObjectMapper objectMapper = converter.getObjectMapper();

        // Then
        assertNotNull(objectMapper);
        assertFalse(objectMapper.getSerializationConfig().isEnabled(com.fasterxml.jackson.databind.SerializationFeature.FAIL_ON_EMPTY_BEANS));
    }

    @Test
    void testHibernateModuleRegistration() {
        // Given
        JacksonConfig jacksonConfig = new JacksonConfig();

        // When
        MappingJackson2HttpMessageConverter converter = jacksonConfig.mappingJackson2HttpMessageConverter();
        ObjectMapper objectMapper = converter.getObjectMapper();

        // Then
        assertNotNull(objectMapper);
        assertTrue(objectMapper.getRegisteredModuleIds().contains("com.fasterxml.jackson.datatype.hibernate6.Hibernate6Module"));
    }
}
