package org.gradle.wrapper;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/** Small bootstrap launcher used when the official wrapper JAR is not available in the build environment. */
public final class GradleWrapperMain {
    private GradleWrapperMain() { }

    public static void main(String[] args) throws Exception {
        File projectDir = new File(".").getCanonicalFile();
        File propertiesFile = new File(projectDir, "gradle/wrapper/gradle-wrapper.properties");
        if (!propertiesFile.isFile()) {
            throw new IllegalStateException("Не найден gradle/wrapper/gradle-wrapper.properties");
        }

        Properties properties = new Properties();
        try (InputStream input = new FileInputStream(propertiesFile)) {
            properties.load(input);
        }

        String distributionUrl = properties.getProperty("distributionUrl");
        if (distributionUrl == null || distributionUrl.trim().isEmpty()) {
            throw new IllegalStateException("В gradle-wrapper.properties отсутствует distributionUrl");
        }

        URL url = new URL(distributionUrl.replace("\\:", ":"));
        String zipName = new File(url.getPath()).getName();
        String distributionName = zipName.endsWith(".zip") ? zipName.substring(0, zipName.length() - 4) : zipName;
        String gradleFolderName = distributionName.replaceFirst("-(bin|all)$", "");

        String gradleHome = System.getenv("GRADLE_USER_HOME");
        if (gradleHome == null || gradleHome.trim().isEmpty()) {
            gradleHome = System.getProperty("user.home") + File.separator + ".gradle";
        }
        File installBase = new File(gradleHome, "wrapper/dists/" + distributionName + "/pz9-bootstrap");
        File gradleHomeDir = new File(installBase, gradleFolderName);
        File gradleExecutable = new File(gradleHomeDir, isWindows() ? "bin/gradle.bat" : "bin/gradle");

        if (!gradleExecutable.isFile()) {
            if (!installBase.exists() && !installBase.mkdirs()) {
                throw new IllegalStateException("Не удалось создать каталог: " + installBase);
            }
            File archive = new File(installBase, zipName);
            System.out.println("Загрузка Gradle: " + distributionUrl);
            try (InputStream in = new BufferedInputStream(url.openStream());
                 BufferedOutputStream out = new BufferedOutputStream(new FileOutputStream(archive))) {
                byte[] buffer = new byte[8192];
                int count;
                while ((count = in.read(buffer)) != -1) out.write(buffer, 0, count);
            }
            unzipSafely(archive, installBase);
            Files.deleteIfExists(archive.toPath());
            if (!isWindows()) gradleExecutable.setExecutable(true);
        }

        if (!gradleExecutable.isFile()) {
            throw new IllegalStateException("Не удалось подготовить Gradle: " + gradleExecutable);
        }

        List<String> command = new ArrayList<String>();
        if (isWindows()) {
            command.add("cmd.exe");
            command.add("/c");
            StringBuilder line = new StringBuilder(quote(gradleExecutable.getAbsolutePath()));
            for (String arg : args) line.append(' ').append(quote(arg));
            command.add(line.toString());
        } else {
            command.add(gradleExecutable.getAbsolutePath());
            for (String arg : args) command.add(arg);
        }
        Process process = new ProcessBuilder(command).directory(projectDir).inheritIO().start();
        System.exit(process.waitFor());
    }

    private static void unzipSafely(File archive, File destination) throws Exception {
        String base = destination.getCanonicalPath() + File.separator;
        try (ZipInputStream zip = new ZipInputStream(new BufferedInputStream(new FileInputStream(archive)))) {
            ZipEntry entry;
            byte[] buffer = new byte[8192];
            while ((entry = zip.getNextEntry()) != null) {
                File output = new File(destination, entry.getName());
                if (!output.getCanonicalPath().startsWith(base)) {
                    throw new SecurityException("Недопустимый путь в архиве Gradle: " + entry.getName());
                }
                if (entry.isDirectory()) {
                    if (!output.exists() && !output.mkdirs()) throw new IllegalStateException("Не удалось создать " + output);
                } else {
                    File parent = output.getParentFile();
                    if (!parent.exists() && !parent.mkdirs()) throw new IllegalStateException("Не удалось создать " + parent);
                    try (BufferedOutputStream out = new BufferedOutputStream(new FileOutputStream(output))) {
                        int count;
                        while ((count = zip.read(buffer)) != -1) out.write(buffer, 0, count);
                    }
                }
                zip.closeEntry();
            }
        }
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase().contains("win");
    }

    private static String quote(String value) {
        return "\"" + value.replace("\"", "\\\"") + "\"";
    }
}
