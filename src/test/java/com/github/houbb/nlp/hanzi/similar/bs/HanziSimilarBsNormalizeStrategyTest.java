package com.github.houbb.nlp.hanzi.similar.bs;

import com.github.houbb.nlp.hanzi.similar.constant.NormalizeStrategy;
import org.junit.Assert;
import org.junit.Test;

/**
 * 归一化策略测试
 *
 * @author binbin.hou
 * @since 1.4.0
 */
public class HanziSimilarBsNormalizeStrategyTest {

    /**
     * 测试默认策略（加权平均）与显式指定加权平均结果一致
     */
    @Test
    public void defaultStrategyTest() {
        double defaultRate = HanziSimilarBs.newInstance()
                .init()
                .similar('末', '未');

        double weightedRate = HanziSimilarBs.newInstance()
                .normalizeStrategy(NormalizeStrategy.WEIGHTED_AVERAGE)
                .init()
                .similar('末', '未');

        System.out.println("默认策略(加权平均): " + defaultRate);
        System.out.println("显式加权平均: " + weightedRate);
        Assert.assertEquals(defaultRate, weightedRate, 0.0001);
    }

    /**
     * 测试三种归一化策略
     */
    @Test
    public void allStrategiesTest() {
        double weightedRate = HanziSimilarBs.newInstance()
                .normalizeStrategy(NormalizeStrategy.WEIGHTED_AVERAGE)
                .init()
                .similar('末', '未');

        double geometricRate = HanziSimilarBs.newInstance()
                .normalizeStrategy(NormalizeStrategy.GEOMETRIC_MEAN)
                .init()
                .similar('末', '未');

        double harmonicRate = HanziSimilarBs.newInstance()
                .normalizeStrategy(NormalizeStrategy.HARMONIC_MEAN)
                .init()
                .similar('末', '未');

        System.out.println("加权平均: " + weightedRate);
        System.out.println("几何平均: " + geometricRate);
        System.out.println("调和平均: " + harmonicRate);

        Assert.assertTrue(weightedRate > 0);
        Assert.assertTrue(geometricRate > 0);
        Assert.assertTrue(harmonicRate > 0);
        Assert.assertTrue(weightedRate <= 1.0);
        Assert.assertTrue(geometricRate <= 1.0);
        Assert.assertTrue(harmonicRate <= 1.0);
    }

    /**
     * 测试相同字符的情况
     */
    @Test
    public void sameCharTest() {
        double weightedRate = HanziSimilarBs.newInstance()
                .normalizeStrategy(NormalizeStrategy.WEIGHTED_AVERAGE)
                .init()
                .similar('测', '测');

        double geometricRate = HanziSimilarBs.newInstance()
                .normalizeStrategy(NormalizeStrategy.GEOMETRIC_MEAN)
                .init()
                .similar('测', '测');

        double harmonicRate = HanziSimilarBs.newInstance()
                .normalizeStrategy(NormalizeStrategy.HARMONIC_MEAN)
                .init()
                .similar('测', '测');

        Assert.assertEquals(1.0, weightedRate, 0.0001);
        Assert.assertEquals(1.0, geometricRate, 0.0001);
        Assert.assertEquals(1.0, harmonicRate, 0.0001);
    }

}
