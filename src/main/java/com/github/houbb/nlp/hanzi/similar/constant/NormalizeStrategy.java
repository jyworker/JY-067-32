package com.github.houbb.nlp.hanzi.similar.constant;

/**
 * 归一化策略枚举
 *
 * @author binbin.hou
 * @since 1.4.0
 */
public enum NormalizeStrategy {

    /**
     * 加权平均（默认）
     */
    WEIGHTED_AVERAGE,

    /**
     * 几何平均
     */
    GEOMETRIC_MEAN,

    /**
     * 调和平均
     */
    HARMONIC_MEAN
}
