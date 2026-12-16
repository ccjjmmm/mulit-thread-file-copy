import java.io.*;
public class iomokuai {
    public static boolean copySingleFile(String sourcePath, String targetPath, int bufferSize) {
        File sourceFile = new File(sourcePath);
        File targetFile = new File(targetPath);
        if (!validateSourceFile(sourceFile)) return false;    // 验证源文件
        createTargetDirectory(targetFile);// 创建目标目录
        try (BufferedInputStream bis = new BufferedInputStream(
                new FileInputStream(sourceFile), bufferSize);
             BufferedOutputStream bos = new BufferedOutputStream(
                     new FileOutputStream(targetFile), bufferSize)) {
            return copyFileContent(bis, bos, bufferSize, sourceFile.getName());
        } catch (IOException e) {
            handleIOException(sourcePath, targetPath, e);
            return false;}}
    private static boolean validateSourceFile(File sourceFile) {
        if (!sourceFile.exists()) {
            System.err.println("错误: 源文件不存在 - " + sourceFile.getPath());
            return false;}
        if (!sourceFile.isFile()) {
            System.err.println("错误: 源路径不是文件 - " + sourceFile.getPath());
            return false;}
        return true;}
    private static void createTargetDirectory(File targetFile) {
        File parentDir = targetFile.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();}}
    private static boolean copyFileContent(BufferedInputStream bis, BufferedOutputStream bos, int bufferSize, String fileName)
            throws IOException {
        byte[] buffer = new byte[bufferSize];
        int bytesRead;
        long totalBytes = 0;
        while ((bytesRead = bis.read(buffer)) != -1) {
            bos.write(buffer, 0, bytesRead);
            totalBytes += bytesRead;}
        bos.flush();
        System.out.println("成功复制: " + fileName + " (" + totalBytes + " 字节)");
        return true;}
    private static void handleIOException(String sourcePath,
                                          String targetPath,
                                          IOException e) {
        System.err.println("IO错误: " + sourcePath + " -> " + targetPath);
        System.err.println("错误信息: " + e.getMessage());}}
