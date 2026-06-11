package io.github.crruley.signal.core;

import java.lang.reflect.Method;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

import static io.github.crruley.signal.utility.Methods.*;

public class Bus {

    private final Map<Class<?>, Set<Invocation>> subscribers;

    public Bus() {
        subscribers = new ConcurrentHashMap<>();
    }

    public void register(Object object) {
        Class<?> clazz = object.getClass();

        while (clazz != null) {
            List<Method> methods = findWithParameterCount(1, findWithAnnotation(Subscribe.class, clazz));

            methods.forEach(method -> {
                Class<?> parameterType = method.getParameterTypes()[0];

                subscribers.computeIfAbsent(parameterType, _ -> new CopyOnWriteArraySet<>())
                    .add(new Invocation(method, object));
            });

            clazz = clazz.getSuperclass();
        }
    }

    public void unregister(Object object) {
        Class<?> clazz = object.getClass();

        while (clazz != null) {
            List<Method> methods = findWithParameterCount(1, findWithAnnotation(Subscribe.class, clazz));

            methods.forEach(method -> {
                Class<?> parameterType = method.getParameterTypes()[0];

                if (subscribers.containsKey(parameterType)) {
                    Set<Invocation> set = subscribers.get(parameterType);

                    set.remove(new Invocation(method, object));

                    if (set.isEmpty()) {
                        subscribers.remove(parameterType);
                    }
                }
            });

            clazz = clazz.getSuperclass();
        }
    }

    public void publish(Event event, Priority priority) {
        Class<?> clazz = event.getClass();

        if (subscribers.containsKey(clazz)) {
            Set<Invocation> invocations = subscribers.get(clazz);

            invocations.forEach(invocation -> invocation.invoke(event));
        }
    }

}