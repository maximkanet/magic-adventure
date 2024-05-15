package com.zavadmak.game.utils;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.logging.Logger;

public class ClassHelper {
    private static final Logger LOGGER = Logger.getLogger(ClassHelper.class.getName());
    private String className;
    private Class<?> clazz = null;

    public ClassHelper(String className) {
        this.className = className;
    }

    public void replacePrefix(String prefix, String replaceTo) {
        className = className.replace(prefix, replaceTo);
    }

    public void prepare() {
        // Get class ...
        if (className == null)
            return;
        try {
            clazz = Class.forName(className);
        } catch (ClassNotFoundException e) {
            LOGGER.warning("ClassHelper: " + e.getMessage());
        }
    }

    public boolean isPrepared() {
        return clazz != null;
    }

    /**
     * Check if clazz has public method
     *
     * @param methodName The method name
     * @return TRUE if clazz has public method, FALSE otherwise
     */
    public boolean hasPublicMethod(String methodName) {
        for (Method m : clazz.getMethods()) {
            if (m.getName().equals(methodName))
                return true;
        }
        return false;
    }

    public Object callMethod(Object o, String methodName, Object... args) {
        // Prepare argument types
        Class<?>[] argTypes = new Class[args.length];
        for (int i = 0; i < argTypes.length; i++) {
            argTypes[i] = args[i].getClass();
        }
        try {
            Method method = clazz.getMethod(methodName, argTypes);
            return method.invoke(o, args);
        } catch (NoSuchMethodException e) {
            LOGGER.warning("ClassHelper: Method " + methodName + " with defined arguments is not found.");
        } catch (InvocationTargetException | IllegalAccessException e) {
            LOGGER.warning("ClassHelper: " + e.getMessage());
        }
        return null;
    }

    public Object newInstance(Object... args) {
        Class<?>[] argsTypes = new Class[args.length];
        for (int i = 0; i < argsTypes.length; i++) {
            argsTypes[i] = args[i].getClass();
        }
        try {
            Constructor<?> constructor = clazz.getConstructor(argsTypes);
            return constructor.newInstance(args);
        } catch (InvocationTargetException | NoSuchMethodException | InstantiationException |
                 IllegalAccessException e) {
            LOGGER.warning("ClassHelper: " + e.getMessage());
        }
        return null;
    }
}
