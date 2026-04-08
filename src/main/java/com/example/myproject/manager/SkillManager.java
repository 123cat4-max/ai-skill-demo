package com.example.myproject.manager;

import com.example.myproject.enums.SkillStatus;
import com.example.myproject.domain.model.AiAnlysisModel;
import com.example.myproject.domain.model.SkillInfo;
import com.example.myproject.skill.BaseSkill;
import com.example.myproject.util.JsonUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class SkillManager {

    @Autowired
    private ApplicationContext applicationContext;

    // 技能注册表
    private final Map<String, SkillInfo> skillRegistry = new HashMap<>();

    // 技能实例缓存
    private final Map<String, BaseSkill> skillInstances = new HashMap<>();

    // 技能分类索引
    private final Map<String, List<SkillInfo>> categoryIndex = new HashMap<>();

    // 技能标签索引
    private final Map<String, List<SkillInfo>> tagIndex = new HashMap<>();

    @PostConstruct
    public void init() {
        // 扫描并注册所有技能
        registerAllSkills();

        // 构建索引
        buildIndexes();

        // 验证技能依赖关系
        validateDependencies();
    }

    /**
     * 注册所有技能
     */
    private void registerAllSkills() {
        // 获取所有BaseSkill的实现类
        Map<String, BaseSkill> skillBeans = applicationContext.getBeansOfType(BaseSkill.class);

        for (Map.Entry<String, BaseSkill> entry : skillBeans.entrySet()) {
            BaseSkill skill = entry.getValue();
            SkillInfo skillInfo = skill.getSkillInfo();

            // 验证技能信息
            validateSkillInfo(skillInfo);

            // 注册技能
            skillRegistry.put(skillInfo.getId(), skillInfo);
            skillInstances.put(skillInfo.getId(), skill);

            System.out.println(String.format("注册技能: %s v%s (%s)",
                    skillInfo.getName(), skillInfo.getVersion(), skillInfo.getId()));
        }
    }

    /**
     * 验证技能信息
     */
    private void validateSkillInfo(SkillInfo skillInfo) {
        if (skillInfo.getDescription() == null || skillInfo.getDescription().isEmpty()) {
            throw new IllegalArgumentException("技能描述不能为空");
        }
    }

    /**
     * 构建索引
     */
    private void buildIndexes() {
        // 清空索引
        categoryIndex.clear();
        tagIndex.clear();

        // 构建分类索引
        for (SkillInfo skillInfo : skillRegistry.values()) {
            // 分类索引
            String category = skillInfo.getCategory();
            categoryIndex.computeIfAbsent(category, k -> new ArrayList<>()).add(skillInfo);

            // 标签索引
            if (skillInfo.getTags() != null) {
                for (String tag : skillInfo.getTags()) {
                    tagIndex.computeIfAbsent(tag, k -> new ArrayList<>()).add(skillInfo);
                }
            }
        }
    }

    /**
     * 验证技能依赖关系
     */
    private void validateDependencies() {
        for (SkillInfo skillInfo : skillRegistry.values()) {
            if (skillInfo.getDependencies() != null) {
                for (String dependencyId : skillInfo.getDependencies()) {
                    if (!skillRegistry.containsKey(dependencyId)) {
                        System.err.println(String.format("警告: 技能 %s 依赖的技能 %s 不存在",
                                skillInfo.getId(), dependencyId));
                    }
                }
            }
        }
    }

    /**
     * 根据问题描述推荐技能
     */
    public List<SkillInfo> recommendSkills(String problemDescription) {
        //解析problemDescription 字段，分析skill_ids
        AiAnlysisModel anlysisModel = JsonUtil.parse(problemDescription, AiAnlysisModel.class);
        String[] recommendedSkillIds = anlysisModel.getRecommendedSkillIds();
        List<SkillRecommendation> recommendations = new ArrayList<>();
        String normalizedDescription = problemDescription.toLowerCase();

        // 1. 基于关键词匹配
        for (SkillInfo skill : skillRegistry.values()) {
            if (skill.getStatus() != SkillStatus.ACTIVE) {
                continue; // 跳过非活跃技能
            }
            if(Arrays.stream(recommendedSkillIds).anyMatch(r->Objects.equals(r, skill.getId()))){
                //获取分数
                double score = calculateMatchScore(skill, normalizedDescription);
                recommendations.add(new SkillRecommendation(skill, score));
            }else{
                double score = calculateMatchScore(skill, normalizedDescription);
                if (score > 0) {
                    recommendations.add(new SkillRecommendation(skill, score));
                }
            }

        }

        // 2. 按匹配分数排序
        recommendations.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));

        // 3. 返回前N个推荐
        return recommendations.stream()
                .limit(1)
                .map(SkillRecommendation::getSkillInfo)
                .collect(Collectors.toList());
    }

    /**
     * 计算技能匹配分数
     */
    private double calculateMatchScore(SkillInfo skill, String description) {
        double score = 0.0;

        // 1. 标签匹配（权重：0.4）
        if (skill.getTags() != null) {
            for (String tag : skill.getTags()) {
                if (description.contains(tag.toLowerCase())) {
                    score += 0.4;
                    break;
                }
            }
        }

        // 2. 分类匹配（权重：0.3）
        if (description.contains(skill.getCategory().toLowerCase())) {
            score += 0.3;
        }

        // 3. 名称匹配（权重：0.2）
        if (description.contains(skill.getName().toLowerCase())) {
            score += 0.2;
        }

        // 4. 描述匹配（权重：0.1）
        if (description.contains(skill.getDescription().toLowerCase())) {
            score += 0.1;
        }
        return Math.min(score, 1.0); // 确保分数不超过1.0
    }

    /**
     * 获取技能实例
     */
    public BaseSkill getSkillInstance(String skillId) {
        BaseSkill skill = skillInstances.get(skillId);
        if (skill == null) {
            throw new IllegalArgumentException("技能不存在: " + skillId);
        }
        return skill;
    }

    /**
     * 获取所有技能
     */
    public List<SkillInfo> getAllSkills() {
        return new ArrayList<>(skillRegistry.values());
    }

    /**
     * 获取活跃技能
     */
    public List<SkillInfo> getActiveSkills() {
        return skillRegistry.values().stream()
                .filter(skill -> skill.getStatus() == SkillStatus.ACTIVE)
                .collect(Collectors.toList());
    }

    /**
     * 根据分类获取技能
     */
    public List<SkillInfo> getSkillsByCategory(String category) {
        return categoryIndex.getOrDefault(category, Collections.emptyList());
    }

    /**
     * 根据标签获取技能
     */
    public List<SkillInfo> getSkillsByTag(String tag) {
        return tagIndex.getOrDefault(tag, Collections.emptyList());
    }

    /**
     * 获取技能信息
     */
    public SkillInfo getSkillInfo(String skillId) {
        SkillInfo skillInfo = skillRegistry.get(skillId);
        if (skillInfo == null) {
            throw new IllegalArgumentException("技能不存在: " + skillId);
        }
        return skillInfo;
    }

    /**
     * 检查技能是否存在
     */
    public boolean skillExists(String skillId) {
        return skillRegistry.containsKey(skillId);
    }

    /**
     * 获取技能依赖图
     */
    public Map<String, List<String>> getSkillDependencyGraph() {
        Map<String, List<String>> graph = new HashMap<>();

        for (SkillInfo skill : skillRegistry.values()) {
            if (skill.getDependencies() != null) {
                graph.put(skill.getId(), new ArrayList<>(skill.getDependencies()));
            } else {
                graph.put(skill.getId(), Collections.emptyList());
            }
        }

        return graph;
    }

    /**
     * 获取技能执行顺序（拓扑排序）
     */
    public List<String> getExecutionOrder(List<String> skillIds) {
        Map<String, List<String>> graph = getSkillDependencyGraph();
        Map<String, Integer> inDegree = new HashMap<>();
        List<String> result = new ArrayList<>();

        // 初始化入度
        for (String skillId : skillIds) {
            inDegree.put(skillId, 0);
        }

        // 计算入度
        for (String skillId : skillIds) {
            List<String> dependencies = graph.get(skillId);
            if (dependencies != null) {
                for (String dep : dependencies) {
                    if (skillIds.contains(dep)) {
                        inDegree.put(skillId, inDegree.get(skillId) + 1);
                    }
                }
            }
        }

        // 拓扑排序
        Queue<String> queue = new LinkedList<>();
        for (String skillId : skillIds) {
            if (inDegree.get(skillId) == 0) {
                queue.offer(skillId);
            }
        }

        while (!queue.isEmpty()) {
            String current = queue.poll();
            result.add(current);

            // 更新依赖当前技能的其他技能的入度
            for (String skillId : skillIds) {
                List<String> dependencies = graph.get(skillId);
                if (dependencies != null && dependencies.contains(current)) {
                    int newDegree = inDegree.get(skillId) - 1;
                    inDegree.put(skillId, newDegree);
                    if (newDegree == 0) {
                        queue.offer(skillId);
                    }
                }
            }
        }

        // 检查是否有环
        if (result.size() != skillIds.size()) {
            throw new IllegalStateException("技能依赖关系存在环");
        }

        return result;
    }

    /**
     * 注册新技能
     */
    public void registerSkill(BaseSkill skill) {
        SkillInfo skillInfo = skill.getSkillInfo();
        validateSkillInfo(skillInfo);

        skillRegistry.put(skillInfo.getId(), skillInfo);
        skillInstances.put(skillInfo.getId(), skill);

        // 更新索引
        updateIndexes(skillInfo);

        System.out.println(String.format("动态注册技能: %s v%s",
                skillInfo.getName(), skillInfo.getVersion()));
    }

    /**
     * 更新索引
     */
    private void updateIndexes(SkillInfo skillInfo) {
        // 更新分类索引
        String category = skillInfo.getCategory();
        categoryIndex.computeIfAbsent(category, k -> new ArrayList<>()).add(skillInfo);

        // 更新标签索引
        if (skillInfo.getTags() != null) {
            for (String tag : skillInfo.getTags()) {
                tagIndex.computeIfAbsent(tag, k -> new ArrayList<>()).add(skillInfo);
            }
        }
    }

    /**
     * 禁用技能
     */
    public void disableSkill(String skillId) {
        SkillInfo skillInfo = skillRegistry.get(skillId);
        if (skillInfo != null) {
            skillInfo.setStatus(SkillStatus.DISABLED);
            skillInfo.setUpdatedAt(LocalDateTime.now());
            System.out.println("禁用技能: " + skillId);
        }
    }

    /**
     * 启用技能
     */
    public void enableSkill(String skillId) {
        SkillInfo skillInfo = skillRegistry.get(skillId);
        if (skillInfo != null) {
            skillInfo.setStatus(SkillStatus.ACTIVE);
            skillInfo.setUpdatedAt(LocalDateTime.now());
            System.out.println("启用技能: " + skillId);
        }
    }

    /**
     * 技能推荐结果
     */
    private static class SkillRecommendation {
        private final SkillInfo skillInfo;
        private final double score;

        public SkillRecommendation(SkillInfo skillInfo, double score) {
            this.skillInfo = skillInfo;
            this.score = score;
        }

        public SkillInfo getSkillInfo() {
            return skillInfo;
        }

        public double getScore() {
            return score;
        }
    }
}