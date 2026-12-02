package com.autopilot.service.deployment.v7.uce.adapters;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public abstract class AbstractFrameworkAdapter implements FrameworkAdapter {

    protected String readFileSafe(File file) {
        if (file == null || !file.exists() || !file.isFile()) {
            return "";
        }
        try {
            return Files.readString(file.toPath());
        } catch (IOException e) {
            return "";
        }
    }

    protected List<File> findFilesWithName(File dir, String filename) {
        List<File> result = new ArrayList<>();
        findFilesWithNameRecursive(dir, filename, result);
        return result;
    }

    private void findFilesWithNameRecursive(File dir, String filename, List<File> result) {
        if (dir == null || !dir.exists() || !dir.isDirectory()) return;
        if (dir.getName().equals("node_modules") || dir.getName().equals(".git") || dir.getName().equals("target")) {
            return;
        }
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isDirectory()) {
                findFilesWithNameRecursive(f, filename, result);
            } else if (f.getName().equalsIgnoreCase(filename)) {
                result.add(f);
            }
        }
    }

    protected List<File> findFilesWithExtension(File dir, String ext) {
        List<File> result = new ArrayList<>();
        findFilesWithExtensionRecursive(dir, ext, result);
        return result;
    }

    private void findFilesWithExtensionRecursive(File dir, String ext, List<File> result) {
        if (dir == null || !dir.exists() || !dir.isDirectory()) return;
        if (dir.getName().equals("node_modules") || dir.getName().equals(".git") || dir.getName().equals("target")) {
            return;
        }
        File[] files = dir.listFiles();
        if (files == null) return;
        for (File f : files) {
            if (f.isDirectory()) {
                findFilesWithExtensionRecursive(f, ext, result);
            } else if (f.getName().toLowerCase().endsWith(ext.toLowerCase())) {
                result.add(f);
            }
        }
    }
}
