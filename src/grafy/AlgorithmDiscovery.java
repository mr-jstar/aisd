package grafy;

import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.jar.*;

/**
 * Szuka algorytmów - klas z metodą main, rozszerzających GraphAlgorithm
 *
 * @author jstar/chatgpt
 */
class AlgorithmDiscovery {

    static List<Class<? extends GraphAlgorithm>> find(Class<? extends GraphAlgorithm> initial) {
        Set<String> names = new TreeSet<>();
        ClassLoader loader = initial.getClassLoader();
        String pkg = initial.getPackageName(), path = pkg.replace('.', '/');
        try {
            Enumeration<URL> resources = loader.getResources(path);
            while (resources.hasMoreElements()) {
                URL url = resources.nextElement();
                if (url.getProtocol().equals("file")) {
                    try (var files = Files.list(Paths.get(url.toURI()))) {
                        files.forEach(f -> add(names, f.getFileName().toString()));
                    }
                } else if (url.getProtocol().equals("jar")) {
                    JarURLConnection connection = (JarURLConnection) url.openConnection();
                    connection.setUseCaches(false);
                    try (JarFile jar = connection.getJarFile()) {
                        jar.stream().filter(e -> e.getName().startsWith(path + "/"))
                                .forEach(e -> add(names, e.getName().substring(path.length() + 1)));
                    }
                }
            }
        } catch (IOException | URISyntaxException e) {
            System.err.println(e);
        }
        // Also handle JARs without explicit package directory entries.
        try {
            URL location = initial.getProtectionDomain().getCodeSource().getLocation();
            File file = new File(location.toURI());
            if (file.isFile()) {
                try (JarFile jar = new JarFile(file)) {
                    jar.stream().filter(e -> e.getName().startsWith(path + "/"))
                            .forEach(e -> add(names, e.getName().substring(path.length() + 1)));
                }
            }
        } catch (Exception e) {
            System.err.println(e);
        }
        List<Class<? extends GraphAlgorithm>> result = new ArrayList<>();
        for (String name : names) {
            try {
                Class<?> c = Class.forName(pkg + "." + name, false, loader);
                if (!GraphAlgorithm.class.isAssignableFrom(c) || Modifier.isAbstract(c.getModifiers())) {
                    continue;
                }
                Method main = c.getDeclaredMethod("main", String[].class);
                if (!Modifier.isPublic(main.getModifiers()) || !Modifier.isStatic(main.getModifiers()) || main.getReturnType() != void.class) {
                    continue;
                }
                c.getDeclaredConstructor();
                result.add(c.asSubclass(GraphAlgorithm.class));
            } catch (ReflectiveOperationException | LinkageError ignored) {
            }
        }
        if (!result.contains(initial)) {
            result.add(initial);
        }
        return result;
    }

    static void add(Set<String> names, String file) {
        if (file.endsWith(".class") && !file.contains("/") && !file.contains("$")) {
            names.add(file.substring(0, file.length() - 6));
        }
    }
}
