package com.autopilot.service.deployment.validation;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Collection;
import java.util.Map;

public class PipelineLogger {

    public static void logEnter(String className, String methodName, Object... args) {
        StringBuilder sb = new StringBuilder();
        sb.append("ENTER ").append(className).append(" ").append(methodName);
        if (args != null && args.length > 0) {
            sb.append(" [");
            for (int i = 0; i < args.length; i++) {
                if (i > 0) sb.append(", ");
                sb.append(formatArg(args[i]));
            }
            sb.append("]");
        }
        System.out.println(sb.toString());
    }

    public static void logExit(String className, String methodName, Object returnedObj) {
        System.out.println("EXIT " + className + " " + methodName + " " + formatArg(returnedObj));
    }

    private static String formatArg(Object arg) {
        if (arg == null) return "null";
        if (arg instanceof String) return "\"" + arg + "\"";
        if (arg instanceof Collection) return "Collection(size=" + ((Collection<?>) arg).size() + ")";
        if (arg instanceof Map) return "Map(size=" + ((Map<?, ?>) arg).size() + ")";
        return arg.getClass().getSimpleName() + "@" + Integer.toHexString(System.identityHashCode(arg));
    }

    public static void dumpObject(Object obj, String stageName) {
        if (obj == null) {
            System.out.println("NULL FIELD Object self non-null " + stageName);
            return;
        }
        Class<?> clazz = obj.getClass();
        Class<?> current = clazz;
        while (current != null && current != Object.class) {
            for (Field field : current.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers())) {
                    continue;
                }
                field.setAccessible(true);
                try {
                    Object val = field.get(obj);
                    if (val == null) {
                        System.out.println("NULL FIELD " + clazz.getSimpleName() + " " + field.getName() + " non-null " + stageName);
                    } else {
                        // Recursively dump elements of collections and maps if they contain nulls
                        if (val instanceof Collection) {
                            for (Object elem : (Collection<?>) val) {
                                if (elem == null) {
                                    System.out.println("NULL FIELD " + clazz.getSimpleName() + "." + field.getName() + " element non-null " + stageName);
                                }
                            }
                        } else if (val instanceof Map) {
                            for (Map.Entry<?, ?> entry : ((Map<?, ?>) val).entrySet()) {
                                if (entry.getKey() == null) {
                                    System.out.println("NULL FIELD " + clazz.getSimpleName() + "." + field.getName() + " key non-null " + stageName);
                                }
                                if (entry.getValue() == null) {
                                    System.out.println("NULL FIELD " + clazz.getSimpleName() + "." + field.getName() + " value non-null " + stageName);
                                }
                            }
                        }
                    }
                } catch (Exception ignored) {
                }
            }
            current = current.getSuperclass();
        }
    }
}
