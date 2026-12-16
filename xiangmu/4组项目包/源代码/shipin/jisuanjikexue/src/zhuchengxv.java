import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
public class zhuchengxv {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== 多线程文件批量复制工具 ===");
        try {
            System.out.print("请输入源文件夹路径: ");// 获取用户输入
            String sourcePath = scanner.nextLine().trim();
            System.out.print("请输入目标文件夹路径: ");
            String targetPath = scanner.nextLine().trim();
            System.out.print("请输入并发线程数(2-4): ");
            int threadCount = Integer.parseInt(scanner.nextLine().trim());
            if (threadCount < 2) threadCount = 2;  // 验证输入
            if (threadCount > 4) threadCount = 4;
            executeFileCopy(sourcePath, targetPath, threadCount);  // 执行文件复制
        } catch (Exception e) {
            System.err.println("程序执行出错: " + e.getMessage());
        } finally {
            scanner.close();}}
    private static void executeFileCopy(String sourcePath,
                                        String targetPath,
                                        int threadCount) {
        long startTime = System.currentTimeMillis();
        try {
            File sourceDir = new File(sourcePath);    // 获取文件列表
            if (!sourceDir.exists() || !sourceDir.isDirectory()) {
                throw new IllegalArgumentException("源文件夹不存在或无效");}
            File[] allFiles = sourceDir.listFiles(File::isFile);
            if (allFiles == null || allFiles.length == 0) {
                System.out.println("源文件夹中没有文件可复制");
                return;}
            System.out.printf("找到 %d 个文件，使用 %d 个线程处理\n",
                    allFiles.length, threadCount);
            List<List<File>> fileDistribution = distributeFiles(allFiles, threadCount); // 分配文件给各线程
            ExecutorService executor = Executors.newFixedThreadPool(threadCount); // 创建线程池
            List<Future<?>> futures = new ArrayList<>();
            AtomicInteger successCount = new AtomicInteger(0);   // 创建计数器
            AtomicInteger failureCount = new AtomicInteger(0);
            for (int i = 0; i < threadCount; i++) {// 提交任务
                List<File> threadFiles = fileDistribution.get(i);
                if (!threadFiles.isEmpty()) {
                    duoxiancheng task = new duoxiancheng(threadFiles, targetPath,
                            i + 1, successCount, failureCount);
                    futures.add(executor.submit(task));}}
            for (Future<?> future : futures) {   // 等待所有任务完成
                future.get();}
            executor.shutdown();// 关闭线程池
            executor.awaitTermination(1, TimeUnit.HOURS);
            long endTime = System.currentTimeMillis();// 输出统计信息
            printStatistics(allFiles.length, successCount.get(),
                    failureCount.get(), endTime - startTime);
        } catch (Exception e) {
            System.err.println("复制过程出错: " + e.getMessage());}}
    private static List<List<File>> distributeFiles(File[] files, int threadCount) {
        List<List<File>> distribution = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            distribution.add(new ArrayList<>());}
        for (int i = 0; i < files.length; i++) {
            int threadIndex = i % threadCount;
            distribution.get(threadIndex).add(files[i]);}
        return distribution;}
    private static void printStatistics(int total, int success, int failure, long timeMs) {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("复制完成！统计信息：");
        System.out.println("=".repeat(50));
        System.out.printf("总文件数: %d\n", total);
        System.out.printf("成功数: %d\n", success);
        System.out.printf("失败数: %d\n", failure);
        System.out.printf("总耗时: %.2f秒\n", timeMs / 1000.0);
        System.out.println("=".repeat(50));}}
