package com.sqnu.server.module.weather.controller;

import com.sqnu.server.common.result.Result;
import com.sqnu.server.module.weather.dto.WeatherDataDTO;
import com.sqnu.server.module.weather.entity.WeatherData;
import com.sqnu.server.module.weather.service.WeatherDataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;

import java.io.StringReader;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 气象数据控制器
 */
@Tag(name = "气象数据管理", description = "气象数据的查询与统计接口")
@RestController
@RequestMapping("/api/v1/weather/data")
@RequiredArgsConstructor
public class WeatherDataController {

    private final WeatherDataService weatherDataService;

    /**
     * 分页查询气象数据
     */
    @Operation(summary = "分页查询气象数据")
    @GetMapping("/page")
    public Result<Page<WeatherData>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        return Result.data(weatherDataService.page(page, size, startDate, endDate));
    }

    /**
     * 获取气象数据摘要（平均温度、总降水量、平均湿度）
     */
    @Operation(summary = "获取气象数据摘要")
    @GetMapping("/summary")
    public Result<Map<String, Object>> getSummary(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        return Result.data(weatherDataService.getSummary(startDate, endDate));
    }

    /**
     * 根据ID查询气象数据详情
     */
    @Operation(summary = "根据ID查询气象数据详情")
    @GetMapping("/{id}")
    public Result<WeatherData> getById(@PathVariable Long id) {
        WeatherData data = weatherDataService.getById(id);
        if (data == null) {
            return Result.error("气象数据不存在");
        }
        return Result.data(data);
    }

    /**
     * 新增气象数据
     */
    @Operation(summary = "新增气象数据")
    @PostMapping
    public Result<WeatherData> create(@Valid @RequestBody WeatherDataDTO dto) {
        return Result.success("新增成功", weatherDataService.create(dto));
    }

    /**
     * 获取实时气象数据（代理Open-Meteo免费API，失败时回退到数据库最新记录）
     */
    @Operation(summary = "获取实时气象数据")
    @GetMapping("/realtime")
    public Result<Map<String, Object>> realtime() {
        Map<String, Object> weather = new LinkedHashMap<>();
        try {
            java.net.http.HttpClient client = java.net.http.HttpClient.newHttpClient();
            java.net.http.HttpRequest req = java.net.http.HttpRequest.newBuilder()
                .uri(java.net.URI.create("https://api.open-meteo.com/v1/forecast?latitude=34.41&longitude=115.65&current=temperature_2m,relative_humidity_2m,precipitation,wind_speed_10m,wind_direction_10m,weather_code"))
                .timeout(java.time.Duration.ofSeconds(5))
                .GET().build();
            java.net.http.HttpResponse<String> resp = client.send(req, java.net.http.HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() == 200) {
                String body = resp.body();
                // 嵌套JSON解析：提取"current":{...}对象
                String currentBlock = extractJsonObject(body, "current");
                if (currentBlock != null) {
                    Double temp = extractJsonNumber(currentBlock, "temperature_2m");
                    Double hum = extractJsonNumber(currentBlock, "relative_humidity_2m");
                    Double precip = extractJsonNumber(currentBlock, "precipitation");
                    Double windKmh = extractJsonNumber(currentBlock, "wind_speed_10m"); // km/h
                    Double windDeg = extractJsonNumber(currentBlock, "wind_direction_10m"); // 角度

                    weather.put("temperature", temp != null ? temp : 0);
                    weather.put("humidity", hum != null ? hum.intValue() : 0);
                    weather.put("precipitation", precip != null ? precip : 0);
                    // 风速 km/h → m/s (÷3.6)
                    weather.put("windSpeed", windKmh != null ? Math.round(windKmh / 3.6 * 10.0) / 10.0 : 0);
                    // 角度 → 风向文字
                    weather.put("windDirection", windDeg != null ? degreesToDirection(windDeg.intValue()) : "--");
                    weather.put("windDirectionDeg", windDeg != null ? windDeg.intValue() : 0);
                    weather.put("weatherCode", extractJsonNumber(currentBlock, "weather_code"));
                    weather.put("source", "Open-Meteo实时");
                    weather.put("updateTime", java.time.LocalDateTime.now().toString());
                    return Result.data(weather);
                }
            }
        } catch (Exception e) {
            // API失败，回退到数据库
        }
        // 回退：返回数据库最新记录
        WeatherData latest = weatherDataService.getLatest();
        if (latest != null) {
            weather.put("temperature", latest.getTemperature());
            weather.put("humidity", latest.getHumidity());
            weather.put("precipitation", latest.getPrecipitation());
            weather.put("windSpeed", latest.getWindSpeed());
            weather.put("windDirection", latest.getWindDirection());
            weather.put("recordDate", latest.getRecordDate().toString());
            weather.put("source", "数据库记录");
            return Result.data(weather);
        }
        return Result.error("暂无气象数据");
    }

    /** 提取JSON对象块，如 "current":{...} */
    private String extractJsonObject(String json, String key) {
        String search = "\"" + key + "\":";
        int idx = json.indexOf(search);
        if (idx < 0) return null;
        int start = json.indexOf("{", idx + search.length());
        if (start < 0) return null;
        int depth = 0;
        int end = start;
        for (int i = start; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '{') depth++;
            else if (c == '}') { depth--; if (depth == 0) { end = i + 1; break; } }
        }
        return json.substring(start, end);
    }

    /** 从JSON中提取数字值 */
    private Double extractJsonNumber(String json, String key) {
        String search = "\"" + key + "\":";
        int idx = json.indexOf(search);
        if (idx < 0) return null;
        int start = idx + search.length();
        while (start < json.length() && (json.charAt(start) == ' ' || json.charAt(start) == '\t')) start++;
        int end = start;
        while (end < json.length() && (Character.isDigit(json.charAt(end)) || json.charAt(end) == '.' || json.charAt(end) == '-')) end++;
        if (end > start) {
            try { return Double.parseDouble(json.substring(start, end)); } catch (NumberFormatException e) { return null; }
        }
        return null;
    }

    /** 风向角度 → 中文方向 */
    private String degreesToDirection(int degrees) {
        String[] dirs = {"北", "东北", "东", "东南", "南", "西南", "西", "西北"};
        double[] bounds = {22.5, 67.5, 112.5, 157.5, 202.5, 247.5, 292.5, 337.5};
        for (int i = 0; i < bounds.length; i++) {
            if (degrees < bounds[i]) return dirs[i];
        }
        return "北";
    }
}
