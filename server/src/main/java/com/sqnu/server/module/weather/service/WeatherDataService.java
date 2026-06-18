package com.sqnu.server.module.weather.service;

import com.sqnu.server.module.weather.dto.WeatherDataDTO;
import com.sqnu.server.module.weather.entity.WeatherData;
import com.sqnu.server.module.weather.repository.WeatherDataRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

/**
 * 气象数据服务层
 */
@Service
@RequiredArgsConstructor
public class WeatherDataService {

    private final WeatherDataRepository weatherDataRepository;

    /**
     * 分页查询气象数据
     *
     * @param page      页码（从1开始）
     * @param size      每页条数
     * @param startDate 开始日期（可选）
     * @param endDate   结束日期（可选）
     * @return 分页结果
     */
    public Page<WeatherData> page(int page, int size, LocalDate startDate, LocalDate endDate) {
        Specification<WeatherData> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (startDate != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("recordDate"), startDate));
            }
            if (endDate != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("recordDate"), endDate));
            }
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
        return weatherDataRepository.findAll(spec, PageRequest.of(page - 1, size));
    }

    /**
     * 根据ID查询气象数据详情
     */
    public WeatherData getById(Long id) {
        return weatherDataRepository.findById(id).orElse(null);
    }

    /**
     * 获取最新一条气象记录
     */
    public WeatherData getLatest() {
        return weatherDataRepository.findTopByOrderByRecordDateDesc();
    }

    /**
     * 新增气象数据
     */
    @Transactional
    public WeatherData create(WeatherDataDTO dto) {
        WeatherData data = new WeatherData();
        copyFromDTO(data, dto);
        return weatherDataRepository.save(data);
    }

    /**
     * 获取气象数据摘要（指定日期范围内的平均温度、总降水量、平均湿度）
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 摘要信息，包含平均温度、总降水量、平均湿度、记录天数
     */
    public Map<String, Object> getSummary(LocalDate startDate, LocalDate endDate) {
        List<WeatherData> dataList = weatherDataRepository.findByRecordDateBetween(startDate, endDate);
        Map<String, Object> summary = new LinkedHashMap<>();

        if (dataList.isEmpty()) {
            summary.put("avgTemperature", BigDecimal.ZERO);
            summary.put("totalPrecipitation", BigDecimal.ZERO);
            summary.put("avgHumidity", BigDecimal.ZERO);
            summary.put("recordDays", 0);
            return summary;
        }

        BigDecimal totalTemp = BigDecimal.ZERO;
        BigDecimal totalPrecip = BigDecimal.ZERO;
        BigDecimal totalHumidity = BigDecimal.ZERO;
        int count = dataList.size();

        for (WeatherData data : dataList) {
            if (data.getTemperature() != null) {
                totalTemp = totalTemp.add(data.getTemperature());
            }
            if (data.getPrecipitation() != null) {
                totalPrecip = totalPrecip.add(data.getPrecipitation());
            }
            if (data.getHumidity() != null) {
                totalHumidity = totalHumidity.add(data.getHumidity());
            }
        }

        summary.put("avgTemperature", totalTemp.divide(new BigDecimal(count), 2, RoundingMode.HALF_UP));
        summary.put("totalPrecipitation", totalPrecip.setScale(2, RoundingMode.HALF_UP));
        summary.put("avgHumidity", totalHumidity.divide(new BigDecimal(count), 2, RoundingMode.HALF_UP));
        summary.put("recordDays", count);
        return summary;
    }

    /**
     * 将DTO字段复制到实体
     */
    private void copyFromDTO(WeatherData data, WeatherDataDTO dto) {
        data.setRecordDate(dto.getRecordDate());
        data.setRecordTime(dto.getRecordTime());
        data.setTemperature(dto.getTemperature());
        data.setMaxTemperature(dto.getMaxTemperature());
        data.setMinTemperature(dto.getMinTemperature());
        data.setHumidity(dto.getHumidity());
        data.setPrecipitation(dto.getPrecipitation());
        data.setWindSpeed(dto.getWindSpeed());
        data.setWindDirection(dto.getWindDirection());
        data.setSunshineHours(dto.getSunshineHours());
        data.setPressure(dto.getPressure());
        data.setDataSource(dto.getDataSource());
    }
}
