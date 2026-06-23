package util;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.Part;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

public class FileUploadUtil {

    private static final String UPLOAD_DIR = "uploads";
    private static final long MAX_SIZE_BYTES = 5 * 1024 * 1024; // 5 MB

    /**
     * Saves an uploaded file part to the server's uploads directory.
     * @param request  the servlet request
     * @param partName the form field name for the file input
     * @param prefix   prefix for the generated filename (e.g. "student_", "teacher_")
     * @return relative path like "uploads/student_abc123.jpg", or null if no file/error
     */
    public static String saveFile(HttpServletRequest request, String partName, String prefix) throws IOException {
        Part filePart;
        try {
            filePart = request.getPart(partName);
        } catch (Exception e) {
            return null; // not multipart or field missing
        }

        if (filePart == null || filePart.getSize() == 0) return null;
        if (filePart.getSize() > MAX_SIZE_BYTES) return null;

        String originalName = Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
        String ext = "";
        int dot = originalName.lastIndexOf('.');
        if (dot >= 0) ext = originalName.substring(dot).toLowerCase();

        // Only allow image types
        if (!ext.matches("\\.(jpg|jpeg|png|gif|webp)")) return null;

        String fileName = (prefix != null ? prefix : "") + UUID.randomUUID().toString().replace("-", "") + ext;

        // Resolve upload directory relative to webapp root
        String uploadPath = request.getServletContext().getRealPath("") + File.separator + UPLOAD_DIR;
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) uploadDir.mkdirs();

        try (InputStream in = filePart.getInputStream()) {
            Files.copy(in, new File(uploadPath + File.separator + fileName).toPath(), StandardCopyOption.REPLACE_EXISTING);
        }

        return UPLOAD_DIR + "/" + fileName;
    }

    /** Deletes an old upload file if it exists */
    public static void deleteOldFile(HttpServletRequest request, String relativePath) {
        if (relativePath == null || relativePath.isEmpty()) return;
        try {
            String fullPath = request.getServletContext().getRealPath("") + File.separator + relativePath.replace("/", File.separator);
            new File(fullPath).delete();
        } catch (Exception ignored) {}
    }
}
