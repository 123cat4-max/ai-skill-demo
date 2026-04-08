package com.example.myproject.manager;

import com.jcraft.jsch.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.*;
import java.nio.file.Files;
import java.util.*;


@Component
@Slf4j
public class RemoteNginxWhitelistManager {

    private static final String HOST = "192.168.99.248";
    private static final String USERNAME = "ticket";
    private static final String PASSWORD = "w4UL5@K63u@I";
    private static final int PORT = 22;

    // 远程服务器路径
    private static final String REMOTE_NGINX_CONF_DIR = "/usr/local/openresty/nginx/conf/vhosts";
    private static final String REMOTE_NGINX_SBIN_DIR = "/usr/local/openresty/nginx/sbin";
    private static final String ALLOW_IP_FILE = "allow.ip";

    // 文件中的区块标识
    private static final String DISTRIBUTION_SECTION = "#分销商";

    private Session session;

    /**
     * 文件内容解析类 - 更新版
     */
    static class FileContent {
        private List<String> lines;
        private Map<String, List<Integer>> sectionLines;

        public FileContent(List<String> lines) {
            this.lines = new ArrayList<>(lines);
            parseSections();
        }

        private void parseSections() {
            sectionLines = new LinkedHashMap<>();
            String currentSection = null;

            for (int i = 0; i < lines.size(); i++) {
                String line = lines.get(i).trim();

                if (line.equals(DISTRIBUTION_SECTION)) {
                    currentSection = line;
                    sectionLines.put(currentSection, new ArrayList<>());
                } else if (currentSection != null) {
                    sectionLines.get(currentSection).add(i);
                }
            }
        }

        public boolean addIpToSection(String ip, String section) {
            if (!sectionLines.containsKey(section)) {
                log.error("未找到区块: {}",section);
                return false;
            }

            if (!isValidIp(ip)) {
                log.error("无效的IP地址: {}",section);
                return false;
            }

            List<Integer> sectionLineIndexes = sectionLines.get(section);
            String newIpLine = generateIpLine(ip);

            // 检查IP是否已存在
            for (int lineIndex : sectionLineIndexes) {
                String line = lines.get(lineIndex).trim();
                if (line.equals(newIpLine)) {
                    log.info("IP已存在:{}", newIpLine);
                    return false;
                }

                // 也检查IP地址是否重复（不同格式）
                String existingIp = extractIpFromLine(line);
                if (ip.equals(existingIp)) {
                    log.info("IP地址已存在:{}", ip);
                    return false;
                }
            }

            // 模块下的第一行添加IP
            return addIpAtSectionStart(section, newIpLine);
        }

        /**
         * 在区块开头添加IP（在区块标识行之后的第一行）
         */
        private boolean addIpAtSectionStart(String section, String newIpLine) {
            for (int i = 0; i < lines.size(); i++) {
                if (lines.get(i).trim().equals(section)) {
                    // 在#分销行之后插入
                    lines.add(i + 1, newIpLine);
                    parseSections();
                    return true;
                }
            }
            return false;
        }

        public boolean removeIpFromSection(String ip, String section) {
            if (!sectionLines.containsKey(section)) {
                return false;
            }

            List<Integer> sectionLineIndexes = sectionLines.get(section);
            boolean removed = false;

            // 从后往前遍历，避免索引变化
            for (int i = sectionLineIndexes.size() - 1; i >= 0; i--) {
                int lineIndex = sectionLineIndexes.get(i);
                String line = lines.get(lineIndex).trim();

                String lineIp = extractIpFromLine(line);
                if (ip.equals(lineIp)) {
                    lines.remove(lineIndex);
                    removed = true;
                    break;
                }
            }

            if (removed) {
                parseSections();
            }

            return removed;
        }

        public List<String> getSectionIps(String section) {
            List<String> ips = new ArrayList<>();

            if (!sectionLines.containsKey(section)) {
                return ips;
            }

            List<Integer> sectionLineIndexes = sectionLines.get(section);

            for (int lineIndex : sectionLineIndexes) {
                String line = lines.get(lineIndex).trim();
                String ip = extractIpFromLine(line);
                if (ip != null) {
                    ips.add(ip);
                }

            }

            return ips;
        }

        /**
         * 获取分销区块的所有IP行（完整格式）
         */
        public List<String> getSectionIpLines(String section) {
            List<String> ipLines = new ArrayList<>();

            if (!sectionLines.containsKey(section)) {
                return ipLines;
            }

            List<Integer> sectionLineIndexes = sectionLines.get(section);

            for (int lineIndex : sectionLineIndexes) {
                String line = lines.get(lineIndex).trim();
                if (isValidIpLine(line)) {
                    ipLines.add(line);
                }
            }

            return ipLines;
        }

        public List<String> getLines() {
            return lines;
        }

        private boolean isValidIpLine(String line) {
            // 提取公共的IP段正则部分
            String ipSegment = "(25[0-5]|2[0-4]\\d|1\\d{2}|[1-9]\\d|\\d)";;
            String ipLinePattern = "^allow\\s+" + ipSegment + "\\." + ipSegment + "\\." + ipSegment + "\\." + ipSegment + "\\s*;$";
            return line.matches(ipLinePattern);
        }

        private String extractIpFromLine(String ipLine) {
            // 提取公共的IP段正则部分
            String ipSegment = "(25[0-5]|2[0-4]\\d|1\\d{2}|[1-9]\\d|\\d)";
            String ipPattern = "("+ipSegment+"\\.){3}"+ipSegment;
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(ipPattern);
            java.util.regex.Matcher matcher = pattern.matcher(ipLine);

            if (matcher.find()) {
                return matcher.group();
            }
            return null;
        }

        private String generateIpLine(String ip) {
            return "allow " + ip + ";";
        }

        private boolean isValidIp(String ip) {
            String ipPattern = "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$";
            return ip.matches(ipPattern);
        }
    }

    // 以下方法保持不变（connect, disconnect, addIpToDistribution, removeIpFromDistribution等）
    // 只需要更新FileContent类的使用

    /**
     * 连接到服务器
     */
    public boolean connect() {
        try {
            JSch jsch = new JSch();
            session = jsch.getSession(USERNAME, HOST, PORT);
            session.setPassword(PASSWORD);

            Properties config = new Properties();
            config.put("StrictHostKeyChecking", "no");
            session.setConfig(config);

            session.connect(30000);
            log.info("成功连接到服务器:{}", HOST);
            return true;

        } catch (JSchException e) {
            log.error("成功连接到服务器:", e.getMessage());
            return false;
        }
    }

    /**
     * 断开连接
     */
    public void disconnect() {
        if (session != null && session.isConnected()) {
            session.disconnect();
            log.info("已断开服务器连接");
        }
    }

    /**
     * 在分销区块添加IP
     */
    public boolean addIpToDistribution(String ip) {
        if (!connect()) {
            return false;
        }

        try {
            // 1. 备份原文件
            if (!backupAllowFile()) {
                throw new Exception("备份文件失败");
            }

            // 2. 读取远程文件内容
            List<String> fileLines = readRemoteFile();
            FileContent fileContent = new FileContent(fileLines);

            // 3. 添加IP到分销区块
            if (!fileContent.addIpToSection(ip, DISTRIBUTION_SECTION)) {
                throw new Exception("添加IP到分销区块失败");
            }

            // 4. 写回远程文件
            if (!writeRemoteFile(fileContent.getLines())) {
                throw new Exception("写入远程文件失败");
            }

            // 5. 测试nginx配置
            if (!testNginxConfig()) {
                throw new Exception("Nginx配置测试失败");
            }

            // 6. 重新加载nginx
            if (!reloadNginx()) {
                throw new Exception("Nginx重新加载失败");
            }

            log.info("成功添加IP{}到分销区块", ip);
            return true;

        } catch (Exception e) {
            log.error("添加IP失败: {}", e.getMessage());
            restoreBackup();
            return false;
        } finally {
            disconnect();
        }
    }

    /**
     * 从分销区块移除IP
     */
    public boolean removeIpFromDistribution(String ip) {
        if (!connect()) {
            return false;
        }

        try {
            // 1. 备份原文件
            if (!backupAllowFile()) {
                throw new Exception("备份文件失败");
            }

            // 2. 读取远程文件内容
            List<String> fileLines = readRemoteFile();
            FileContent fileContent = new FileContent(fileLines);

            // 3. 从分销区块移除IP
            if (!fileContent.removeIpFromSection(ip, DISTRIBUTION_SECTION)) {
                log.error("IP不存在: {}", ip);
                return false;
            }

            // 4. 写回远程文件
            if (!writeRemoteFile(fileContent.getLines())) {
                throw new Exception("写入远程文件失败");
            }

            // 5. 测试nginx配置
            if (!testNginxConfig()) {
                throw new Exception("Nginx配置测试失败");
            }

            // 6. 重新加载nginx
            if (!reloadNginx()) {
                throw new Exception("Nginx重新加载失败");
            }

            log.info("成功从分销区块移除IP: {}", ip);
            return true;

        } catch (Exception e) {
            log.error("移除IP失败: {}", e.getMessage());
            restoreBackup();
            return false;
        } finally {
            disconnect();
        }
    }

    /**
     * 获取分销区块的所有IP
     */
    public List<String> getDistributionIps() {
        if (!connect()) {
            return new ArrayList<>();
        }

        try {
            List<String> fileLines = readRemoteFile();
            FileContent fileContent = new FileContent(fileLines);
            return fileContent.getSectionIps(DISTRIBUTION_SECTION);

        } catch (Exception e) {
            log.error("获取IP列表失败: {}", e.getMessage());
            return new ArrayList<>();
        } finally {
            disconnect();
        }
    }

    /**
     * 获取分销区块的所有IP行（完整格式）
     */
    public List<String> getDistributionIpLines() {
        if (!connect()) {
            return new ArrayList<>();
        }

        try {
            List<String> fileLines = readRemoteFile();
            FileContent fileContent = new FileContent(fileLines);
            return fileContent.getSectionIpLines(DISTRIBUTION_SECTION);

        } catch (Exception e) {
            log.error("获取IP列表失败: ", e.getMessage());
            return new ArrayList<>();
        } finally {
            disconnect();
        }
    }

    // 以下辅助方法保持不变
    private List<String> readRemoteFile() throws Exception {
        ChannelSftp channel = null;
        try {
            channel = (ChannelSftp) session.openChannel("sftp");
            channel.connect(5000);
            String remoteFilePath = String.format("%s/%s",REMOTE_NGINX_CONF_DIR,ALLOW_IP_FILE);
            List<String> lines = new ArrayList<>();

            File tempFile = File.createTempFile("allow_ip", ".tmp");
            channel.get(remoteFilePath, tempFile.getAbsolutePath());

            try (BufferedReader reader = new BufferedReader(new FileReader(tempFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    lines.add(line);
                }
            }

            deleteFile(tempFile);
            return lines;

        } finally {
            if (channel != null && channel.isConnected()) {
                channel.disconnect();
            }
        }
    }

    private boolean writeRemoteFile(List<String> lines) {
        ChannelSftp channel = null;
        try {
            channel = (ChannelSftp) session.openChannel("sftp");
            channel.connect(5000);

            File tempFile = File.createTempFile("allow_ip", ".tmp");
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(tempFile))) {
                for (String line : lines) {
                    writer.write(line);
                    writer.newLine();
                }
            }
            String remoteFilePath = String.format("%s/%s",REMOTE_NGINX_CONF_DIR,ALLOW_IP_FILE);

            channel.put(tempFile.getAbsolutePath(), remoteFilePath);

            deleteFile(tempFile);
            return true;

        } catch (Exception e) {
            log.error("写入远程文件失败: ", e.getMessage());
            return false;
        } finally {
            if (channel != null && channel.isConnected()) {
                channel.disconnect();
            }
        }
    }

    private static void deleteFile(File tempFile) {
        try {
            Files.delete(tempFile.toPath());
        } catch (IOException e) {
            log.error("readRemoteFile===>临时文件删除失败: ", e);
        }
    }

    private boolean backupAllowFile() {
        try {
            String timestamp = String.valueOf(System.currentTimeMillis());
            String backupCommand = String.format(
                    "cp %s/%s %s/%s.backup.%s",
                    REMOTE_NGINX_CONF_DIR, ALLOW_IP_FILE,
                    REMOTE_NGINX_CONF_DIR, ALLOW_IP_FILE, timestamp
            );

            return executeCommand(backupCommand);

        } catch (Exception e) {
            log.error("备份文件失败: ", e.getMessage());
            return false;
        }
    }

    private boolean restoreBackup() {
        try {
            String restoreCommand = String.format(
                    "cd %s && ls -t %s.backup.* | head -1 | xargs -I {} cp {} %s",
                    REMOTE_NGINX_CONF_DIR, ALLOW_IP_FILE, ALLOW_IP_FILE
            );

            boolean success = executeCommand(restoreCommand);
            if (success) {
                log.info("已恢复备份文件");
            }
            return success;

        } catch (Exception e) {
            log.error("恢复备份失败: ", e.getMessage());
            return false;
        }
    }

    private boolean testNginxConfig() {
        String command = "cd " + REMOTE_NGINX_SBIN_DIR + " && ./nginx -t";
        return executeCommand(command);
    }

    private boolean reloadNginx() {
        String command = "cd " + REMOTE_NGINX_SBIN_DIR + " && ./nginx -s reload";
        return executeCommand(command);
    }

    private boolean executeCommand(String command) {
        ChannelExec channel = null;
        try {
            channel = (ChannelExec) session.openChannel("exec");
            channel.setCommand(command);
            channel.setInputStream(null);

            InputStream in = channel.getInputStream();
            InputStream err = channel.getErrStream();

            channel.connect(5000);

            StringBuilder output = new StringBuilder();
            byte[] tmp = new byte[1024];
            while (true) {
                while (in.available() > 0) {
                    int i = in.read(tmp, 0, 1024);
                    if (i < 0) break;
                    output.append(new String(tmp, 0, i));
                }
                if (channel.isClosed()) {
                    if (in.available() > 0) continue;
                    break;
                }
                Thread.sleep(100);
            }

            StringBuilder error = new StringBuilder();
            while (err.available() > 0) {
                int i = err.read(tmp, 0, 1024);
                if (i < 0) break;
                error.append(new String(tmp, 0, i));
            }

            int exitStatus = channel.getExitStatus();

            if (output.length() > 0) {
                log.info("命令输出:{} ", output);
            }
            if (error.length() > 0) {
                log.info("错误输出:{} ", error);
            }

            return exitStatus == 0;

        } catch (InterruptedException e) {
            log.error("执行命令失败: ", e);
            return false;
        } catch (Exception e) {
            log.error("执行命令失败: ", e);
            return false;
        } finally {
            if (channel != null && channel.isConnected()) {
                channel.disconnect();
            }
        }
    }

    // 测试方法
    public static void main(String[] args) {
        RemoteNginxWhitelistManager manager = new RemoteNginxWhitelistManager();

        // 测试添加IP
        boolean success = manager.addIpToDistribution("120.25.210.179");
        log.info("添加结果:{} ", success);

        // 获取分销区块IP列表
        List<String> ips = manager.getDistributionIps();
        log.info("分销区块IP:{} ", ips);

        // 获取完整IP行格式
        List<String> ipLines = manager.getDistributionIpLines();
        log.info("分销区块IP行:{} ", ipLines);

        // 测试移除IP
        boolean removeSuccess = manager.removeIpFromDistribution("120.25.210.179");
        log.info("移除结果:{} ", removeSuccess);
    }
}