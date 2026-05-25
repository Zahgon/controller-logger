package io.github.logger.controller.bean;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class RequestContext {

    private final Map<String, String> context = new LinkedHashMap<>(4);

    public RequestContext() {
        // no-op constructor
    }

    public RequestContext(@Nonnull Map<String, String> context) {
        context.forEach((key, value) -> this.context.put(key, value != null ? value : "null"));
    }

    public RequestContext add(@Nonnull String key, @Nullable String value) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public boolean equals(Object o) {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public int hashCode() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }

    @Override
    public String toString() {
        throw new UnsupportedOperationException("STUB: not implemented");
    }
}
