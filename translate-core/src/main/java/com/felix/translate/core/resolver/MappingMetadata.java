package com.felix.translate.core.resolver;

import com.felix.translate.core.annotation.FieldMapping;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class MappingMetadata {

    public final List<SingleMapping> mappings;

    private MappingMetadata(List<SingleMapping> mappings) {
        this.mappings = Collections.unmodifiableList(mappings);
    }

    public static MappingMetadata fromMethodAndTarget(Method mapperMethod, Class<?> targetClass) {
        List<SingleMapping> list = new ArrayList<>();
        for (FieldMapping fm : mapperMethod.getAnnotationsByType(FieldMapping.class)) {
            list.add(SingleMapping.of(fm));
        }
        mergeFromTargetClass(list, targetClass);
        return new MappingMetadata(list);
    }

    private static void mergeFromTargetClass(List<SingleMapping> list, Class<?> targetClass) {
        Class<?> c = targetClass;
        while (c != null && c != Object.class) {
            for (Field f : c.getDeclaredFields()) {
                if (f.isAnnotationPresent(FieldMapping.class)) {
                    FieldMapping fm = f.getAnnotation(FieldMapping.class);
                    String target = fm.targetField().isEmpty() ? f.getName() : fm.targetField();
                    boolean exists = list.stream().anyMatch(m -> m.targetField.equals(target));
                    if (!exists) {
                        list.add(SingleMapping.of(fm, target));
                    } else {
                        SingleMapping existing = list.stream()
                                .filter(m -> m.targetField.equals(target)).findFirst().orElse(null);
                        if (existing != null && existing.defaultValue == null
                                && !fm.defaultValue().isEmpty()) {
                            SingleMapping merged = new SingleMapping(
                                    existing.targetField, existing.sourceField,
                                    existing.resolverClass, existing.resolverBeanName,
                                    existing.fieldLevelResolver,
                                    fm.defaultValue());
                            list.replaceAll(m -> m == existing ? merged : m);
                        }
                    }
                }
            }
            c = c.getSuperclass();
        }
    }

    public static class SingleMapping {
        public final String targetField;
        public final String sourceField;
        public final Class<?> resolverClass;
        public final String resolverBeanName;
        public final String defaultValue;
        public final boolean fieldLevelResolver;

        private SingleMapping(String targetField, String sourceField,
                              Class<?> resolverClass, String resolverBeanName,
                              boolean fieldLevelResolver,
                              String defaultValue) {
            this.targetField = targetField;
            this.sourceField = sourceField;
            this.resolverClass = resolverClass;
            this.resolverBeanName = resolverBeanName;
            this.fieldLevelResolver = fieldLevelResolver;
            this.defaultValue = defaultValue.isEmpty() ? null : defaultValue;
        }

        public static SingleMapping of(FieldMapping fm) { return of(fm, null); }

        public static SingleMapping of(FieldMapping fm, String explicitTargetField) {
            String target = (explicitTargetField != null && !explicitTargetField.isEmpty())
                    ? explicitTargetField : fm.targetField();
            String src = fm.sourceField();
            boolean fieldLevel = !src.isEmpty();
            if (src.isEmpty() && !target.isEmpty()) {
                src = target;
            } else if (src.isEmpty()) {
                src = "";
            }
            return new SingleMapping(target, src,
                    fm.resolverClass() == Void.class ? null : fm.resolverClass(),
                    fm.resolverBeanName().isEmpty() ? null : fm.resolverBeanName(),
                    fieldLevel,
                    fm.defaultValue());
        }

        public boolean hasResolver() {
            return resolverClass != null || resolverBeanName != null;
        }
    }
}
