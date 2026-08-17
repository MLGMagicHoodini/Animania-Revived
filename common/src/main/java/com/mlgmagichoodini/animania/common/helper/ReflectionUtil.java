package com.mlgmagichoodini.animania.common.helper;

import com.mlgmagichoodini.animania.AnimaniaCommon;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

public class ReflectionUtil {

    private static final Map<Class<?>, Map<String, Method>> methodCache = new HashMap<>();
    private static final Map<Class<?>, Map<String, Field>> fieldCache = new HashMap<>();

    @Nullable
    public static Method findMethod(Class<?> clazz, String methodName, Class<?>... parameterTypes) {
        Map<String, Method> classMethods = methodCache.computeIfAbsent(clazz, k -> new HashMap<>());

        return classMethods.computeIfAbsent(methodName, k -> {
            try {
                Method m = clazz.getDeclaredMethod(methodName, parameterTypes);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException e) {
                AnimaniaCommon.LOG.error("Could not find method {} in {}", methodName, clazz.getName());
                return null;
            }
        });
    }

    @Nullable
    public static Field findField(Class<?> clazz, String... fieldNames) {
        Map<String, Field> classFields = fieldCache.computeIfAbsent(clazz, k -> new HashMap<>());

        return classFields.computeIfAbsent(fieldNames[0], k -> {
            for (String name : fieldNames) {
                try {
                    Field f = clazz.getDeclaredField(name);
                    f.setAccessible(true);
                    return f;
                } catch (NoSuchFieldException ignored) {}
            }
            AnimaniaCommon.LOG.error("Could not find field(s) {} in {}", String.join("/", fieldNames), clazz.getName());
            return null;
        });
    }
}