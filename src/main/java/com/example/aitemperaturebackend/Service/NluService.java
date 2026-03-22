package com.example.aitemperaturebackend.Service;

import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.example.aitemperaturebackend.Repository.SensorDataRepository; // 1. 导入你的 Repository
import com.example.aitemperaturebackend.Model.SensorData; // 2. 导入你的设备实体类

@Service
public class NluService {

    // 定义指令的JSON结构
    private static class Command {
        public String action;
        public Map<String, Object> payload;

        public Command(String action, Map<String, Object> payload) {
            this.action = action;
            this.payload = payload;
        }
    }
    private final SensorDataRepository sensorDataRepository;
    public NluService(SensorDataRepository sensorDataRepository) {
        this.sensorDataRepository = sensorDataRepository; // 用传入的参数初始化 final 变量
    }

    public Object parseCommand(String text) {
        text = text.replaceAll("[，。？！]", ""); // 移除标点符号

        // 规则1: 切换工厂场景
        Pattern switchFactoryPattern = Pattern.compile("切换到工厂([A-Za-z0-9]+)(场景)?");
        Matcher switchFactoryMatcher = switchFactoryPattern.matcher(text);

        if (switchFactoryMatcher.find()) {
            String factoryId = switchFactoryMatcher.group(1).trim(); // group(1) 现在会正确捕获到 "B"

            String factoryName = "工厂" + factoryId.toUpperCase();
            System.out.println("NLU Service parsed factoryName: " + factoryName); // 这次会打印 "工厂B"

            Map<String, Object> payload = new HashMap<>();
            payload.put("factoryName", factoryName);
            return new Command("SWITCH_FACTORY", payload);
        }

        // 规则2: 显示设备详情
//        Pattern showDetailsPattern = Pattern.compile("(查看|显示|查找)(.*?)设备(的)?(详情|详细信息)");
//        Matcher showDetailsMatcher = showDetailsPattern.matcher(text);
//        if (showDetailsMatcher.find()) {
//            String deviceId = showDetailsMatcher.group(2).trim();
//            Map<String, Object> payload = new HashMap<>();
//            payload.put("deviceId", deviceId);
//            return new Command("SHOW_DEVICE_DETAILS", payload);
//        }
        // --- 规则2: 显示设备详情 (重大升级) ---
        Pattern showDetailsPattern = Pattern.compile("(查看|显示|查找)设备(.*?)的?(详情|详细信息)");
        Matcher showDetailsMatcher = showDetailsPattern.matcher(text);
        if (showDetailsMatcher.find()) {
            String query = showDetailsMatcher.group(2).trim(); // "四" 或者 "MOCK-0004"

            // 4. 将中文数字转为阿拉伯数字
            String arabicQuery = convertChineseNumberToArabic(query); // "四" -> "4"

            // 5. 获取所有设备的ID列表
            // 注意: 这里假设你有一个方法能获取所有设备ID，我们直接从数据库查
            List<String> allDeviceIds = sensorDataRepository.findAllDeviceIds(); // 你需要在Repository中实现这个方法

            // 6. 执行查找逻辑
            List<String> matchedDevices = allDeviceIds.stream()
                    .filter(id -> id.equalsIgnoreCase(arabicQuery) || id.contains(arabicQuery))
                    .collect(Collectors.toList());

            // 7. 根据查找结果返回不同指令
            if (matchedDevices.size() == 1) {
                // 精确找到一个，返回成功指令
                Map<String, Object> payload = new HashMap<>();
                payload.put("deviceId", matchedDevices.get(0));
                return new Command("SHOW_DEVICE_DETAILS", payload);
            } else if (matchedDevices.size() > 1) {
                // 找到多个，提示用户更具体一些
                Map<String, Object> payload = new HashMap<>();
                payload.put("message", "找到了多个包含'" + arabicQuery + "'的设备，请说出更完整的设备ID。");
                return new Command("AMBIGUOUS_RESULT", payload);
            } else {
                // 一个都没找到
                Map<String, Object> payload = new HashMap<>();
                payload.put("originalText", text);
                return new Command("COMMAND_NOT_RECOGNIZED", payload);
            }
        }

        // 规则3: 查找温度最高的设备
        if (text.contains("温度最高") || text.contains("最热的设备")) {
            return new Command("FIND_HIGHEST_TEMP_DEVICE", new HashMap<>());
        }

        // 如果所有规则都不匹配
        Map<String, Object> payload = new HashMap<>();
        payload.put("originalText", text);
        return new Command("COMMAND_NOT_RECOGNIZED", payload);
    }
    // 8. 新增中文数字转换方法 (可以先支持简单的一到十)
    private String convertChineseNumberToArabic(String chineseNumber) {
        Map<Character, Character> map = new HashMap<>();
        map.put('一', '1');
        map.put('二', '2');
        map.put('三', '3');
        map.put('四', '4');
        map.put('五', '5');
        map.put('六', '6');
        map.put('七', '7');
        map.put('八', '8');
        map.put('九', '9');
//        map.put('十', "10"); // 虽然设备ID里可能没有"10"，但先加上

        // 简单的单字符替换
        if (chineseNumber.length() == 1 && map.containsKey(chineseNumber.charAt(0))) {
            return String.valueOf(map.get(chineseNumber.charAt(0)));
        }
        return chineseNumber; // 如果不是简单的中文数字，返回原样
    }
}