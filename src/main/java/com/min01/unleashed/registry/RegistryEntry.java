package com.min01.unleashed.registry;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * Small loader-neutral holder used to keep the upstream {@code .get()} call
 * sites readable while Fabric performs eager vanilla registry registration.
 */
public final class RegistryEntry<T> implements Supplier<T>
{
    private final T value;

    public RegistryEntry(T value)
    {
        this.value = Objects.requireNonNull(value);
    }

    @Override
    public T get()
    {
        return this.value;
    }
}
