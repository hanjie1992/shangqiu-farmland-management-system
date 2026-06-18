package com.sqnu.server.module.ai.service;

import com.sqnu.server.module.ai.entity.AiConversation;
import com.sqnu.server.module.ai.repository.AiConversationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * AI对话服务层
 * 模拟DeepSeek API进行农业知识问答
 */
@Service
@RequiredArgsConstructor
public class AiChatService {

    private final AiConversationRepository aiConversationRepository;

    /**
     * AI对话（模拟模式，根据关键词返回预设答案）
     *
     * @param userId   用户ID
     * @param question 用户提问
     * @return AI回答记录
     */
    @Transactional
    public AiConversation chat(Long userId, String question) {
        return chat(userId, question, null);
    }

    /**
     * AI对话（支持指定会话ID）
     *
     * @param userId    用户ID
     * @param question  用户提问
     * @param sessionId 会话ID（可选，为空则自动生成）
     * @return AI回答记录
     */
    @Transactional
    public AiConversation chat(Long userId, String question, String sessionId) {
        AiConversation conversation = new AiConversation();
        conversation.setUserId(userId);
        conversation.setQuestion(question);

        // 会话ID处理：为空则生成新的
        if (sessionId == null || sessionId.isBlank()) {
            sessionId = UUID.randomUUID().toString().replace("-", "");
        }
        conversation.setSessionId(sessionId);

        // 模拟AI回答：根据关键词匹配返回预设答案
        String answer = generateMockAnswer(question);
        conversation.setAnswer(answer);

        // 判断类别
        String category = classifyQuestion(question);
        conversation.setCategory(category);

        // 估算Token使用量
        int tokens = (question.length() + answer.length()) / 2 + 10;
        conversation.setTokensUsed(tokens);

        conversation.setModel("deepseek");
        return aiConversationRepository.save(conversation);
    }

    /**
     * 查询用户对话历史（分页）
     *
     * @param userId 用户ID
     * @param page   页码（从1开始）
     * @param size   每页条数
     * @return 对话记录列表
     */
    public Page<AiConversation> history(Long userId, int page, int size) {
        return aiConversationRepository.findAll(
                PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createTime"))
        );
    }

    /**
     * 查询指定会话的对话历史
     *
     * @param sessionId 会话ID
     * @return 该会话的所有对话记录
     */
    public List<AiConversation> sessionHistory(String sessionId) {
        return aiConversationRepository.findBySessionId(sessionId);
    }

    /**
     * 判断问题类别
     */
    private String classifyQuestion(String question) {
        if (question == null) return "其他";
        if (question.contains("施肥") || question.contains("肥料") || question.contains("养分")) {
            return "施肥咨询";
        }
        if (question.contains("病虫害") || question.contains("虫子") || question.contains("病害") || question.contains("虫害")) {
            return "病虫害咨询";
        }
        if (question.contains("种") || question.contains("品种") || question.contains("播种") || question.contains("育苗")) {
            return "种植技术";
        }
        if (question.contains("补贴") || question.contains("政策") || question.contains("规定")) {
            return "政策咨询";
        }
        return "其他";
    }

    /**
     * 模拟AI回答（根据关键词匹配预设知识）
     */
    private String generateMockAnswer(String question) {
        if (question == null || question.isBlank()) {
            return "您好，我是农田管理智能助手，请问有什么可以帮助您的？";
        }

        // 施肥相关
        if (question.contains("施肥") || question.contains("肥料")) {
            return "关于施肥管理的建议：\n" +
                    "1. 基肥施用：建议在播种前每亩施用腐熟有机肥2000-3000公斤，配合复合肥(N-P2O5-K2O:15-15-15)30-40公斤。\n" +
                    "2. 追肥时期：小麦拔节期追施尿素10-15公斤/亩；玉米大喇叭口期追施尿素20-25公斤/亩。\n" +
                    "3. 叶面追肥：在作物生长关键期可使用0.2%磷酸二氢钾溶液进行叶面喷施，每7-10天一次。\n" +
                    "4. 测土配方施肥：建议根据土壤测试结果，缺什么补什么，缺多少补多少，实现精准施肥。\n" +
                    "请注意：施用肥料时应避免雨天和大风天气，施肥后适量灌溉可提高肥料利用率。";
        }

        // 病虫害相关
        if (question.contains("病虫害") || question.contains("病害") || question.contains("虫害")) {
            return "关于病虫害防治的建议：\n" +
                    "1. 小麦赤霉病：抽穗扬花期如遇连续阴雨天气，应及时喷施戊唑醇或氰烯菌酯进行预防，每亩用25%戊唑醇可湿性粉剂30-40克。\n" +
                    "2. 玉米螟：在玉米大喇叭口期，每亩用3%辛硫磷颗粒剂1.5-2公斤拌细土撒施于心叶中。\n" +
                    "3. 稻飞虱：当百丛虫量达到1000头时，每亩用25%吡蚜酮可湿性粉剂20-30克兑水喷雾。\n" +
                    "4. 综合防治策略：坚持\"预防为主，综合防治\"方针，合理轮作，选用抗病品种，保护和利用天敌。\n" +
                    "5. 绿色防控技术：推广使用杀虫灯、性诱剂、黄板等物理防治手段，减少化学农药使用量。";
        }

        // 种植相关
        if (question.contains("种") || question.contains("播种") || question.contains("品种")) {
            return "关于种植技术的建议：\n" +
                    "1. 品种选择：应选择通过国家或省级审定的适宜当地种植的优良品种，注意品种的生育期、抗逆性和产量潜力。\n" +
                    "2. 播种时间：小麦适播期为10月上中旬（日平均气温16-18℃）；夏玉米应在6月上中旬抢墒播种。\n" +
                    "3. 合理密植：小麦每亩基本苗15-20万株；玉米每亩种植密度4000-5000株，根据品种特性调整。\n" +
                    "4. 间作套种：推广玉米-大豆带状复合种植技术，玉米带宽2行、大豆带宽3-4行，可有效提高土地产出率。\n" +
                    "5. 轮作倒茬：合理轮作可改善土壤结构，减少病虫害发生，建议采用禾本科-豆科作物轮作模式。";
        }

        // 灌溉相关
        if (question.contains("灌溉") || question.contains("浇水") || question.contains("水")) {
            return "关于灌溉管理的建议：\n" +
                    "1. 灌溉时期：小麦越冬水在11月下旬至12月上旬（日平均气温3-5℃时）；返青水在2月下旬至3月上旬。\n" +
                    "2. 灌溉量：冬小麦全生育期需水量约350-500立方米/亩，每次灌水40-60立方米/亩为宜。\n" +
                    "3. 节水灌溉技术：建议采用喷灌、滴灌等高效节水灌溉方式，可比传统漫灌节水30%-50%。\n" +
                    "4. 墒情监测：0-20cm土层含水量低于田间持水量的60%时需灌溉，高于80%时应排水降渍。\n" +
                    "5. 关键需水期：小麦拔节期、抽穗灌浆期，玉米大喇叭口期、灌浆期是水分临界期，应保证水分供应。";
        }

        // 默认回答
        return "您好！我是农田管理智能助手，很高兴为您服务。\n\n" +
                "我可以为您提供以下方面的帮助：\n" +
                "1. 施肥管理：科学施肥方案、测土配方施肥建议\n" +
                "2. 病虫害防治：病虫害识别、防治措施推荐\n" +
                "3. 种植技术：品种选择、播种技术、田间管理\n" +
                "4. 灌溉管理：灌溉方案制定、节水技术应用\n" +
                "5. 农业政策：农业补贴政策、土地政策解读\n\n" +
                "请直接输入您的问题，例如：\"如何科学施肥？\"、\"小麦赤霉病如何防治？\"等。";
    }
}
