package com.github.houbb.nlp.hanzi.similar.core;

import com.github.houbb.nlp.hanzi.similar.api.IHanziSimilar;
import com.github.houbb.nlp.hanzi.similar.api.IHanziSimilarContext;
import com.github.houbb.nlp.hanzi.similar.constant.NormalizeStrategy;

import java.util.Map;

/**
 * 汉字相似度算法核心实现
 * @author binbin.hou
 * @since 1.0.0
 */
public class HanziSimilar implements IHanziSimilar {

    /**
     * 相似度
     *
     * @param context 上下文
     * @return 结果
     * @since 1.0.0
     */
    @Override
    public double similar(final IHanziSimilarContext context, String charOne, String charTwo) {
        //1. 是否相同
        if(charOne.equals(charTwo)) {
            return 1.0;
        }

        //2. 是否用户自定义
        Map<String, Double> defineMap = context.userDefineData().dataMap();
        String defineKey = charOne+charTwo;
        if(defineMap.containsKey(defineKey)) {
            return defineMap.get(defineKey);
        }

        //3. 通过权重计算获取
        //3.1 四角编码
        IHanziSimilar sijiaoSimilar = context.sijiaoSimilar();
        double sijiaoScore = sijiaoSimilar.similar(context, charOne, charTwo);
        double sijiaoRate = context.sijiaoRate();

        //3.2 结构
        IHanziSimilar jiegouSimilar = context.jiegouSimilar();
        double jiegouScore = jiegouSimilar.similar(context, charOne, charTwo);
        double jiegouRate = context.jiegouRate();

        //3.3 部首
        IHanziSimilar bushouSimilar = context.bushouSimilar();
        double bushouScore = bushouSimilar.similar(context, charOne, charTwo);
        double bushouRate = context.bushouRate();

        //3.4 笔画
        IHanziSimilar biahuashuSimilar = context.bihuashuSimilar();
        double bihuashuScore = biahuashuSimilar.similar(context, charOne, charTwo);
        double bihuashuRate = context.bihuashuRate();

        //3.5 拼音
        IHanziSimilar pinyinSimilar = context.pinyinSimilar();
        double pinyinScore = pinyinSimilar.similar(context, charOne, charTwo);
        double pinyinRate = context.pinyinRate();

        //3.6 拆字
        IHanziSimilar chaiziSimiar = context.chaiziSimiar();
        double chaiziScore = chaiziSimiar.similar(context, charOne, charTwo);
        double chaiziRate = context.chaiziRate();

        //4. 根据归一化策略计算总分
        NormalizeStrategy strategy = context.normalizeStrategy();
        if (strategy == null) {
            strategy = NormalizeStrategy.WEIGHTED_AVERAGE;
        }

        switch (strategy) {
            case GEOMETRIC_MEAN:
                return calculateGeometricMean(
                        new double[]{sijiaoScore, jiegouScore, bushouScore, bihuashuScore, pinyinScore, chaiziScore},
                        new double[]{sijiaoRate, jiegouRate, bushouRate, bihuashuRate, pinyinRate, chaiziRate}
                );
            case HARMONIC_MEAN:
                return calculateHarmonicMean(
                        new double[]{sijiaoScore, jiegouScore, bushouScore, bihuashuScore, pinyinScore, chaiziScore},
                        new double[]{sijiaoRate, jiegouRate, bushouRate, bihuashuRate, pinyinRate, chaiziRate}
                );
            case WEIGHTED_AVERAGE:
            default:
                return calculateWeightedAverage(
                        new double[]{sijiaoScore, jiegouScore, bushouScore, bihuashuScore, pinyinScore, chaiziScore},
                        new double[]{sijiaoRate, jiegouRate, bushouRate, bihuashuRate, pinyinRate, chaiziRate}
                );
        }
    }

    /**
     * 计算加权平均（默认策略，与原实现一致）
     * @param scores 各维度加权后的分数
     * @param rates 各维度的权重
     * @return 归一化后的相似度
     * @since 1.4.0
     */
    private double calculateWeightedAverage(double[] scores, double[] rates) {
        double totalScore = 0;
        double totalRate = 0;
        for (int i = 0; i < scores.length; i++) {
            totalScore += scores[i];
            totalRate += rates[i];
        }
        if (totalScore <= 0) {
            return 0;
        }
        double result = totalScore / totalRate;
        return result > 1.0 ? 1.0 : result;
    }

    /**
     * 计算加权几何平均
     * 公式: (Π(s_i^w_i))^(1/Σw_i)，其中 s_i 是归一化后的原始分数，w_i 是权重
     * @param scores 各维度加权后的分数
     * @param rates 各维度的权重
     * @return 归一化后的相似度
     * @since 1.4.0
     */
    private double calculateGeometricMean(double[] scores, double[] rates) {
        double totalRate = 0;
        double logSum = 0.0;
        int validCount = 0;

        for (int i = 0; i < scores.length; i++) {
            double rate = rates[i];
            if (rate <= 0) {
                continue;
            }
            totalRate += rate;
            // 获取归一化的原始分数 (0~1)，并裁剪到 [0, 1] 范围
            double rawScore = rate > 0 ? scores[i] / rate : 0.0;
            if (rawScore > 1.0) {
                rawScore = 1.0;
            }
            if (rawScore > 0) {
                logSum += rate * Math.log(rawScore);
                validCount++;
            }
        }

        if (totalRate <= 0 || validCount == 0) {
            return 0;
        }

        double result = Math.exp(logSum / totalRate);
        return result > 1.0 ? 1.0 : result;
    }

    /**
     * 计算加权调和平均
     * 公式: Σw_i / Σ(w_i / s_i)，其中 s_i 是归一化后的原始分数，w_i 是权重
     * @param scores 各维度加权后的分数
     * @param rates 各维度的权重
     * @return 归一化后的相似度
     * @since 1.4.0
     */
    private double calculateHarmonicMean(double[] scores, double[] rates) {
        double totalRate = 0;
        double denominatorSum = 0.0;
        int validCount = 0;
        double epsilon = 1e-10;

        for (int i = 0; i < scores.length; i++) {
            double rate = rates[i];
            if (rate <= 0) {
                continue;
            }
            totalRate += rate;
            // 获取归一化的原始分数 (0~1)，并裁剪到 [0, 1] 范围
            double rawScore = rate > 0 ? scores[i] / rate : 0.0;
            if (rawScore > 1.0) {
                rawScore = 1.0;
            }
            if (rawScore > epsilon) {
                denominatorSum += rate / rawScore;
                validCount++;
            }
        }

        if (totalRate <= 0 || validCount == 0 || denominatorSum <= 0) {
            return 0;
        }

        double result = totalRate / denominatorSum;
        return result > 1.0 ? 1.0 : result;
    }

}
