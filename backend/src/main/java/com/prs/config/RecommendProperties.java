package com.prs.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "recommend")
public class RecommendProperties {

    private double tagWeight = 2.0;
    private double categoryWeight = 1.0;
    private double ratingWeight = 1.5;

    public double getTagWeight() {
        return tagWeight;
    }

    public void setTagWeight(double tagWeight) {
        this.tagWeight = tagWeight;
    }

    public double getCategoryWeight() {
        return categoryWeight;
    }

    public void setCategoryWeight(double categoryWeight) {
        this.categoryWeight = categoryWeight;
    }

    public double getRatingWeight() {
        return ratingWeight;
    }

    public void setRatingWeight(double ratingWeight) {
        this.ratingWeight = ratingWeight;
    }
}
