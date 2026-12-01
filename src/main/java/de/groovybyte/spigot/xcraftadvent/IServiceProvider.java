package de.groovybyte.spigot.xcraftadvent;

import org.jspecify.annotations.Nullable;

public interface IServiceProvider {

    <S> @Nullable S getService(Class<? extends S> serviceType);

    default <S> S getRequiredService(Class<? extends S> serviceType) {
        S service = getService(serviceType);
        if (service == null) {
            throw new IllegalStateException(
                    "Required service is not registered: " + serviceType.getName());
        }
        return service;
    }
}
