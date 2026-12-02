package com.roadmap.m13;

import com.roadmap.common.DemoLog;
import java.util.logging.Logger;

import java.io.IOException;
import java.io.InputStream;

/** C141-C142: Demonstrates class loading/linking phases and parent-first delegation. */
public final class ClassLoadingDemo {
    private static final Logger LOG = DemoLog.get(ClassLoadingDemo.class);
    private ClassLoadingDemo() { }

    public static void run() throws Exception {
        String target = LoadedSample.class.getName();
        ClassLoader child = new SampleLoader(LoadedSample.class.getClassLoader(), target);
        Class<?> loaded = child.loadClass(target);
        Object sample = loaded.getDeclaredConstructor().newInstance();
        LOG.info("C141 custom-loaded class says: " + loaded.getMethod("message").invoke(sample));
        LOG.info("C142 String delegated to platform loader: " +
                (String.class.getClassLoader() == null));
        LOG.info("Loading obtains bytes; verification/preparation/resolution link them; initialization runs static initializers.");
    }

    public static class LoadedSample {
        public String message() { return "loaded by " + getClass().getClassLoader().getClass().getSimpleName(); }
    }

    private static final class SampleLoader extends ClassLoader {
        private final String childFirstName;
        SampleLoader(ClassLoader parent, String childFirstName) { super(parent); this.childFirstName = childFirstName; }
        @Override protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
            if (name.equals(childFirstName)) {
                Class<?> loaded = findLoadedClass(name);
                if (loaded == null) loaded = findClass(name);
                if (resolve) resolveClass(loaded);
                return loaded;
            }
            return super.loadClass(name, resolve);
        }
        @Override protected Class<?> findClass(String name) throws ClassNotFoundException {
            String resource = "/" + name.replace('.', '/') + ".class";
            try (InputStream input = ClassLoadingDemo.class.getResourceAsStream(resource)) {
                if (input == null) throw new ClassNotFoundException(name);
                byte[] bytes = input.readAllBytes();
                return defineClass(name, bytes, 0, bytes.length);
            } catch (IOException e) { throw new ClassNotFoundException(name, e); }
        }
    }
}
