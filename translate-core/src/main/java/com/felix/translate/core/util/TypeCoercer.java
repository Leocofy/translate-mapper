package com.felix.translate.core.util;

import com.felix.translate.core.base.BaseEnum;

public final class TypeCoercer {

    private TypeCoercer() {}

    public static Object coerce(String raw, Class<?> targetType) {
        if (raw == null || raw.isEmpty()) return null;
        try {
            if (targetType == String.class) return raw;
            if (targetType == int.class || targetType == Integer.class) return Integer.parseInt(raw);
            if (targetType == long.class || targetType == Long.class) return Long.parseLong(raw);
            if (targetType == double.class || targetType == Double.class) return Double.parseDouble(raw);
            if (targetType == float.class || targetType == Float.class) return Float.parseFloat(raw);
            if (targetType == boolean.class || targetType == Boolean.class) return Boolean.parseBoolean(raw);
            if (targetType == short.class || targetType == Short.class) return Short.parseShort(raw);
            if (targetType == byte.class || targetType == Byte.class) return Byte.parseByte(raw);
            if (targetType == char.class || targetType == Character.class) return raw.charAt(0);
            if (targetType.isEnum()) {
                @SuppressWarnings({"unchecked", "rawtypes"})
                Enum<?> value = Enum.valueOf((Class<Enum>) targetType, raw);
                if (value instanceof BaseEnum) {
                    return ((BaseEnum) value).getValue();
                }
                return value;
            }
        } catch (IllegalArgumentException ignored) {
        }
        return raw;
    }
}
