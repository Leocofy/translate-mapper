package com.felix.translate.core.resolver;

import com.felix.translate.core.exception.MappingException;

import java.lang.reflect.Field;

public final class ReflectiveResolver {

    private ReflectiveResolver() {}

    public static Object readField(Object source, String fieldName) {
        if (source == null || fieldName == null || fieldName.isEmpty()) return null;
        if (fieldName.contains(".")) return readNested(source, fieldName);
        Field f = findField(source.getClass(), fieldName);
        if (f == null) return null;
        try {
            if (!f.canAccess(source)) f.setAccessible(true);
            return f.get(source);
        } catch (IllegalAccessException e) {
            throw new MappingException("无法读取字段: " + source.getClass().getName() + "#" + fieldName, e);
        }
    }

    public static void writeField(Object target, String fieldName, Object value) {
        if (target == null) return;
        Field f = findField(target.getClass(), fieldName);
        if (f == null) {
            throw new MappingException("目标字段不存在: " + target.getClass().getName() + "#" + fieldName);
        }
        try {
            if (!f.canAccess(target)) f.setAccessible(true);
            f.set(target, value);
        } catch (IllegalAccessException e) {
            throw new MappingException("无法写入字段: " + target.getClass().getName() + "#" + fieldName, e);
        }
    }

    private static Object readNested(Object source, String path) {
        Object current = source;
        for (String part : path.split("\\.")) {
            if (current == null) return null;
            current = readField(current, part);
        }
        return current;
    }

    public static Field findField(Class<?> cls, String name) {
        Class<?> c = cls;
        while (c != null && c != Object.class) {
            try {
                return c.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
            }
            c = c.getSuperclass();
        }
        return null;
    }
}
