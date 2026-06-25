package com.felix.translate.core.engine;

import com.felix.translate.core.annotation.TranslateMapper;
import com.felix.translate.core.exception.MappingException;
import com.felix.translate.core.resolver.MappingMetadata;
import com.felix.translate.core.resolver.MappingResolver;
import com.felix.translate.core.resolver.ReflectiveResolver;
import com.felix.translate.core.util.TypeCoercer;
import org.springframework.beans.factory.ListableBeanFactory;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Function;

public class MapperInvocationHandler implements InvocationHandler {

    private final ListableBeanFactory beanFactory;
    private final Class<?> mapperInterface;
    private final Class<?> targetClass;
    private final Class<?> sourceClass;
    private final ConcurrentMap<Method, MappingMetadata> cache = new ConcurrentHashMap<>();

    public MapperInvocationHandler(ListableBeanFactory beanFactory, Class<?> mapperInterface) {
        this.beanFactory = beanFactory;
        this.mapperInterface = mapperInterface;
        Class<?>[] found = resolveClasses(mapperInterface);
        this.targetClass = found[0];
        this.sourceClass = found[1];
    }

    private static Class<?>[] resolveClasses(Class<?> mapperInterface) {
        TranslateMapper mi = mapperInterface.getAnnotation(TranslateMapper.class);
        if (mi != null) {
            Class<?> t = mi.targetClass() == Void.class ? null : mi.targetClass();
            Class<?> s = mi.sourceClass() == Void.class ? null : mi.sourceClass();
            if (t != null) return new Class<?>[]{t, s};
        }
        Class<?> t = null, s = null;
        for (Method m : mapperInterface.getDeclaredMethods()) {
            Class<?> rt = m.getReturnType();
            if (rt != null && rt != Void.TYPE && rt != Object.class && t == null) t = rt;
            if (m.getParameterCount() >= 1) {
                Class<?> p0 = m.getParameterTypes()[0];
                if (p0 != null && p0 != Object.class && s == null) s = p0;
            }
            if (t != null && s != null) break;
        }
        if (t == null) {
            throw new MappingException("无法确定 targetClass，请在方法返回具体类型，或标注 @TranslateMapper(targetClass=...)");
        }
        return new Class<?>[]{t, s};
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if (isJavaLangMethod(method)) return method.invoke(this, args);
        if (args == null || args.length != 1) {
            throw new MappingException("Mapper 方法必须只接收一个参数(Source): " + method.getName());
        }
        Object source = args[0];
        Object target = createTarget();
        if (source == null) return target;

        MappingMetadata meta = cache.computeIfAbsent(method,
                m -> MappingMetadata.fromMethodAndTarget(m, targetClass));

        for (MappingMetadata.SingleMapping sm : meta.mappings) {
            Object raw = resolveValue(sm, source);
            if (raw == null && sm.defaultValue != null) {
                raw = applyDefault(sm);
            }
            ReflectiveResolver.writeField(target, sm.targetField, raw);
        }
        return target;
    }

    private Object applyDefault(MappingMetadata.SingleMapping sm) {
        Field targetField = ReflectiveResolver.findField(targetClass, sm.targetField);
        if (targetField == null) return sm.defaultValue;
        return TypeCoercer.coerce(sm.defaultValue, targetField.getType());
    }

    private Object resolveValue(MappingMetadata.SingleMapping sm, Object source) {
        if (sm.hasResolver()) {
            MappingResolver<Object, Object> resolver = findResolver(sm);
            return resolver.apply(source);
        }
        return ReflectiveResolver.readField(source, sm.sourceField);
    }

    private MappingResolver<Object, Object> findResolver(MappingMetadata.SingleMapping sm) {
        Object bean = null;
        if (sm.resolverBeanName != null) {
            try {
                bean = beanFactory.getBean(sm.resolverBeanName);
            } catch (Exception ignored) {}
            if (bean == null) {
                bean = findBeanBySpringNaming(sm.resolverBeanName);
            }
            if (bean == null) {
                throw new MappingException("Spring 容器中未找到 Resolver Bean: " + sm.resolverBeanName);
            }
        } else {
            bean = findBeanByType(sm.resolverClass);
            if (bean == null) {
                try {
                    bean = sm.resolverClass.getDeclaredConstructor().newInstance();
                } catch (Exception ignore) {}
            }
            if (bean == null) {
                throw new MappingException("Spring 容器中未找到 Resolver Bean: " + sm.resolverClass.getName());
            }
        }
        return wrap(bean);
    }

    private Object findBeanBySpringNaming(String name) {
        if (name == null) return null;
        String[] names = beanFactory.getBeanNamesForType(MappingResolver.class);
        for (String n : names) {
            if (name.equals(n)) {
                try { return beanFactory.getBean(n); } catch (Exception ignored) {}
            }
            String simple = extractSimple(n);
            if (name.equals(simple) || name.equals(decapitalize(simple))) {
                try { return beanFactory.getBean(n); } catch (Exception ignored) {}
            }
        }
        return null;
    }

    private Object findBeanByType(Class<?> type) {
        if (type == null) return null;
        try {
            String[] names = beanFactory.getBeanNamesForType(type);
            if (names.length > 0) return beanFactory.getBean(names[0]);
        } catch (Exception ignored) {}
        return null;
    }

    private static String extractSimple(String name) {
        int dot = name.lastIndexOf('.');
        int dollar = name.lastIndexOf('$');
        int last = Math.max(dot, dollar);
        return last >= 0 ? name.substring(last + 1) : name;
    }

    @SuppressWarnings("unchecked")
    private MappingResolver<Object, Object> wrap(Object bean) {
        if (bean instanceof MappingResolver) {
            return (MappingResolver<Object, Object>) bean;
        }
        if (bean instanceof Function) {
            Function<Object, Object> f = (Function<Object, Object>) bean;
            return f::apply;
        }
        throw new MappingException("Resolver 必须实现 MappingResolver 或 Function: " + bean.getClass().getName());
    }

    private Object createTarget() {
        try {
            return targetClass.getDeclaredConstructor().newInstance();
        } catch (NoSuchMethodException e) {
            throw new MappingException("目标类必须拥有无参构造: " + targetClass.getName());
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
            throw new MappingException("无法实例化目标类: " + targetClass.getName(), e);
        }
    }

    private boolean isJavaLangMethod(Method m) {
        return m.getDeclaringClass() == Object.class;
    }

    private static String decapitalize(String name) {
        if (name == null || name.isEmpty()) return name;
        char[] c = name.toCharArray();
        c[0] = Character.toLowerCase(c[0]);
        return new String(c);
    }
}
