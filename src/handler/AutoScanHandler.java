package handler;

import annotation.AutoScan;
import annotation.Component;

import java.io.File;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.net.URL;
import java.util.*;
import java.util.stream.Collectors;

public class AutoScanHandler {
    private final Map<Class<?>, Object> container = new HashMap<>();

    public AutoScanHandler(String basePackage) throws InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException, ClassNotFoundException {
        System.out.println(basePackage+"package scan");

        Set<Class<?>> components = findComponents(basePackage);
        instanceClasses(components);
        autoScanDependencyInjection();
        System.out.println("di container ready");
    }

    public <T> T getInstance(Class<T> type){
        return (T) container.get(type);
    }

    private void autoScanDependencyInjection() throws IllegalAccessException {
        for (Object instance : container.values()) {
            for (Field field : instance.getClass().getDeclaredFields()) {
                if (field.isAnnotationPresent(AutoScan.class)) {
                    Class<?> dependencyType = field.getType();
                    Object dependency = container.get(dependencyType);

                    if (dependency != null) {
                        field.setAccessible(true);
                        field.set(instance,dependency);
                        System.out.println("auto scan dependency injection success"+instance.getClass().getSimpleName() + "->" + dependency.getClass().getSimpleName());
                    }else{
                        System.out.println("auto scan dependency injection fail");
                    }
                }
            }
        }
    }

    private void instanceClasses(Set<Class<?>> components) throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {
        for (Class<?> component : components) {
            Object instance = component.getDeclaredConstructor().newInstance();
            container.put(component, instance);
            for (Class<?> i : component.getInterfaces()) {
                container.put(i, instance);
                System.out.println("interface register to container -> " + i.getName());
            }

            System.out.println(component.getName() + " instance ready");
        }
    }

    private Set<Class<?>> findComponents(String basePackage) throws ClassNotFoundException {

        String path = basePackage.replace(".", "/");
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        URL resource = classLoader.getResource(path);

        if (resource == null) {
            throw new RuntimeException("can not find resource " + path);
        }

        File directory = new File(resource.getFile());

        return scanDirectory(directory, basePackage).stream()
                .filter(result -> result.isAnnotationPresent(Component.class))
                .collect(Collectors.toSet());
    }

    private Set<Class<?>> scanDirectory(File directory, String packageName) throws ClassNotFoundException {
        Set<Class<?>> result = new HashSet<>();
        if (!directory.exists())
            return result;

        for (File file : directory.listFiles()) {
            if (file.isDirectory()) {
                String nextPackageName = packageName.isEmpty() ? file.getName() : packageName + "." + file.getName();
                result.addAll(scanDirectory(file, nextPackageName));
            } else if (file.getName().endsWith(".class")) {
                String simpleClassName = file.getName().substring(0, file.getName().length() - 6);
                String className = packageName.isEmpty() ? simpleClassName : packageName + "." + simpleClassName;
                result.add(Class.forName(className));
            }
        }
        return result;
    }


}
