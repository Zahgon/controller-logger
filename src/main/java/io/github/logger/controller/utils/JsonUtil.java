package io.github.logger.controller.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.io.IOException;
import java.lang.reflect.Type;

public class JsonUtil {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Nonnull
    public String toJson(@Nullable Object object) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    public <T> T fromJson(@Nonnull String json, @Nonnull Type type) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
