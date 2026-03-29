package org.example.smoothieshop.utils;

import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public class ImageHandler {

    // Choose image file and return the selected File object
    public static File chooseImageFile(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Image");

        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        return fileChooser.showOpenDialog(stage);
    }

    // Copy image to project's images folder and return the new path
    public static String copyImageToProject(File sourceFile) throws IOException {
        if (sourceFile == null) {
            throw new IllegalArgumentException("Source file cannot be null");
        }

        // Create or use images folder
        File imageFolder = new File("src/images");
        if (!imageFolder.exists()) {
            imageFolder.mkdirs();
        }

        // Generate unique filename using timestamp
        String newFileName = System.currentTimeMillis() + "_" + sourceFile.getName();
        File destFile = new File(imageFolder, newFileName);

        // Copy the file
        Files.copy(sourceFile.toPath(), destFile.toPath());

        // Return the absolute path
        return destFile.getAbsolutePath();
    }

    // Copy image to project with custom destination folder
    public static String copyImageToProject(File sourceFile, String destinationFolder) throws IOException {
        if (sourceFile == null) {
            throw new IllegalArgumentException("Source file cannot be null");
        }

        File imageFolder = new File(destinationFolder);
        if (!imageFolder.exists()) {
            imageFolder.mkdirs();
        }

        String newFileName = System.currentTimeMillis() + "_" + sourceFile.getName();
        File destFile = new File(imageFolder, newFileName);

        Files.copy(sourceFile.toPath(), destFile.toPath());

        return destFile.getAbsolutePath();
    }

    // Validate if file is an image
    public static boolean isValidImageFile(File file) {
        if (file == null || !file.exists()) {
            return false;
        }

        String fileName = file.getName().toLowerCase();
        return fileName.endsWith(".png") ||
                fileName.endsWith(".jpg") ||
                fileName.endsWith(".jpeg") ||
                fileName.endsWith(".gif");
    }

    // Get just the filename from path
    public static String getFileNameFromPath(String path) {
        if (path == null || path.isEmpty()) {
            return "";
        }
        return new File(path).getName();
    }
}