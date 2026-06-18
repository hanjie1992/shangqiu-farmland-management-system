package com.sqnu.server.module.ai.service;

import com.sqnu.server.module.ai.entity.AiDiagnosisRecord;
import com.sqnu.server.module.ai.repository.AiDiagnosisRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * AI病虫害诊断服务层
 * 模拟AI图像识别进行病虫害诊断
 */
@Service
@RequiredArgsConstructor
public class AiDiagnosisService {

    private final AiDiagnosisRecordRepository aiDiagnosisRecordRepository;

    /**
     * AI病虫害诊断（模拟模式，根据描述关键词进行诊断）
     *
     * @param userId      用户ID
     * @param plotId      地块ID
     * @param imageUrl    图片URL
     * @param description 症状描述
     * @return AI诊断记录
     */
    @Transactional
    public AiDiagnosisRecord diagnose(Long userId, Long plotId, String imageUrl, String description) {
        AiDiagnosisRecord record = new AiDiagnosisRecord();
        record.setUserId(userId);
        record.setPlotId(plotId);
        record.setImageUrl(imageUrl);

        // 根据描述进行模拟诊断
        String[] diagnosisResult = analyzeSymptoms(description);
        record.setDiagnosisResult(diagnosisResult[0]);
        record.setConfidence(new BigDecimal(diagnosisResult[1]));
        record.setSuggestedTreatment(diagnosisResult[2]);

        return aiDiagnosisRecordRepository.save(record);
    }

    /**
     * 查询用户诊断历史（分页）
     *
     * @param page   页码（从1开始）
     * @param size   每页条数
     * @param userId 用户ID（可选）
     * @return 诊断记录分页结果
     */
    public Page<AiDiagnosisRecord> history(int page, int size, Long userId) {
        return aiDiagnosisRecordRepository.findAll(
                PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createTime"))
        );
    }

    /**
     * 根据症状描述进行模拟诊断分析
     *
     * @param description 症状描述
     * @return [诊断结果, 置信度, 建议处理措施]
     */
    private String[] analyzeSymptoms(String description) {
        if (description == null || description.isBlank()) {
            return new String[]{
                    "无法诊断：未提供症状描述",
                    "0",
                    "请描述作物出现的异常症状，包括：叶片颜色变化、是否有斑点、植株是否枯萎、根部情况等。"
            };
        }

        // 叶片发黄相关
        if (description.contains("黄") || description.contains("黄化") || description.contains("褪绿")) {
            if (description.contains("叶脉") || description.contains("脉间")) {
                return new String[]{
                        "疑似缺素症（缺氮或缺铁）",
                        "78.50",
                        "1. 缺氮：追施尿素10-15公斤/亩，或叶面喷施0.5%尿素溶液。\n" +
                        "2. 缺铁：叶面喷施0.2%-0.5%硫酸亚铁溶液，每5-7天一次，连续2-3次。\n" +
                        "3. 增施有机肥改善土壤结构，提高土壤供肥能力。\n" +
                        "4. 建议采集土壤样本进行养分含量检测。"
                };
            }
            if (description.contains("斑点") || description.contains("锈")) {
                return new String[]{
                        "疑似条锈病或叶锈病",
                        "82.30",
                        "1. 发病初期喷施25%三唑酮可湿性粉剂1500-2000倍液。\n" +
                        "2. 也可选用12.5%烯唑醇可湿性粉剂2000-3000倍液喷雾。\n" +
                        "3. 每7-10天喷一次，连续2-3次，注意交替用药。\n" +
                        "4. 加强田间管理，降低田间湿度，合理密植保持通风透光。"
                };
            }
            return new String[]{
                    "疑似生理性黄化或病害初期",
                    "65.00",
                    "1. 检查土壤水分状况，排除干旱或涝渍影响。\n" +
                    "2. 追施氮肥和微量元素肥料。\n" +
                    "3. 注意观察症状发展，如出现病斑请再次诊断。\n" +
                    "4. 建议咨询当地农技人员进行现场诊断。"
            };
        }

        // 枯萎相关
        if (description.contains("枯") || description.contains("萎蔫") || description.contains("萎")) {
            if (description.contains("根部") || description.contains("根")) {
                return new String[]{
                        "疑似根腐病或枯萎病",
                        "75.60",
                        "1. 发病初期用70%甲基硫菌灵可湿性粉剂800-1000倍液灌根。\n" +
                        "2. 或用50%多菌灵可湿性粉剂500倍液灌根，每株灌药液200-300毫升。\n" +
                        "3. 及时清除病株，带出田外销毁，病穴撒施石灰消毒。\n" +
                        "4. 实行轮作倒茬，避免连作，选用抗病品种。"
                };
            }
            return new String[]{
                    "疑似干旱胁迫或青枯病",
                    "70.20",
                    "1. 立即灌溉补水，缓解干旱胁迫。\n" +
                    "2. 如为青枯病：用72%农用链霉素可溶性粉剂4000倍液灌根。\n" +
                    "3. 加强田间排水，防止田间积水。\n" +
                    "4. 增施钾肥，提高植株抗逆性。"
            };
        }

        // 虫害相关
        if (description.contains("虫") || description.contains("咬") || description.contains("啃食") || description.contains("蛀")) {
            if (description.contains("蚜虫") || description.contains("蚜")) {
                return new String[]{
                        "疑似蚜虫危害",
                        "90.00",
                        "1. 当百株蚜量达到500头时，进行化学防治。\n" +
                        "2. 每亩用10%吡虫啉可湿性粉剂15-20克兑水喷雾。\n" +
                        "3. 保护瓢虫、食蚜蝇等天敌，可在田边种植蜜源植物。\n" +
                        "4. 清除田间杂草，减少蚜虫中间寄主。"
                };
            }
            return new String[]{
                    "疑似虫害（种类待定）",
                    "60.00",
                    "1. 检查叶片正反面和茎基部，确定害虫种类。\n" +
                    "2. 合理选用杀虫剂：鳞翅目害虫可用甲维盐、氯虫苯甲酰胺等。\n" +
                    "3. 建议拍摄清晰虫体照片进行精准识别。\n" +
                    "4. 推广应用杀虫灯和性诱剂进行物理防治。"
            };
        }

        // 霉/粉/斑相关
        if (description.contains("霉") || description.contains("白粉") || description.contains("粉状")) {
            return new String[]{
                    "疑似白粉病或霜霉病",
                    "80.10",
                    "1. 白粉病：用25%三唑酮可湿性粉剂1500倍液喷雾。\n" +
                    "2. 霜霉病：用72%霜脲·锰锌可湿性粉剂600-800倍液喷雾。\n" +
                    "3. 及时清除病叶，增加田间通风透光。\n" +
                    "4. 避免偏施氮肥，增施磷钾肥增强植株抗性。"
            };
        }

        // 默认诊断
        return new String[]{
                "症状需进一步确认",
                "40.00",
                "根据您提供的描述，暂时无法确定具体的病虫害类型。建议采取以下措施：\n" +
                "1. 拍摄清晰的病害部位照片（叶片正反面、茎基部等）再次提交诊断。\n" +
                "2. 观察并补充信息：发生范围、蔓延速度、近期天气条件等。\n" +
                "3. 采集典型病株样本送至当地植保站进行实验室鉴定。\n" +
                "4. 在确诊前，可先采取农业防治措施：清除病残体、加强通风、合理水肥。"
        };
    }
}
