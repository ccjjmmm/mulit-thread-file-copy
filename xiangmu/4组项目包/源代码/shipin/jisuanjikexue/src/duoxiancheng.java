import java.io.File;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
public class duoxiancheng implements Runnable{
    private final List<File> fileList;
    private final String targetPath;
    private final int threadId;
    private final AtomicInteger successCounter;
    private final AtomicInteger failureCounter;
    public duoxiancheng(List<File> fileList, String targetPath,
                    int threadId, AtomicInteger successCounter,
                    AtomicInteger failureCounter) {
        this.fileList = fileList;
        this.targetPath = targetPath;
        this.threadId = threadId;
        this.successCounter = successCounter;
        this.failureCounter = failureCounter;}
    @Override
    public void run() {
        int totalFiles = fileList.size();
        System.out.printf("线程%d: 开始处理 %d 个文件\n", threadId, totalFiles);
        for (int i = 0; i < totalFiles; i++) {
            File sourceFile = fileList.get(i);
            processFile(sourceFile, i + 1, totalFiles);}}
    private void processFile(File sourceFile, int current, int total) {
        String fileName = sourceFile.getName();
        String targetFilePath = targetPath + File.separator + fileName;
        synchronized (duoxiancheng.class) { // 线程同步：避免文件冲突
            if (new File(targetFilePath).exists()) {
                System.err.printf("线程%d: 文件已存在，跳过 - %s\n", threadId, fileName);
                return;}}
        System.out.printf("线程%d: 正在复制 %s [%d/%d]\n", // 执行复制
                threadId, fileName, current, total);
        boolean success = iomokuai .copySingleFile(
                sourceFile.getAbsolutePath(),
                targetFilePath,
                8192 );
        if (success) {// 更新计数器
            successCounter.incrementAndGet();
        } else {
            failureCounter.incrementAndGet();}
        int progress = (int) ((current * 100.0) / total);// 打印进度
        System.out.printf("线程%d: 进度 %d%%\n", threadId, progress);}}
