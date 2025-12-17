package com.sms.myapp.service.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Yapay zeka tarafından dashboard analizi için kullanılan DTO.
 */
public class OpenAIDashboardDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String overallSummary;
    private Map<String, Integer> categoryDistribution = new HashMap<>();
    private Map<String, Integer> priorityDistribution = new HashMap<>();
    private List<String> topIssues = new ArrayList<>();
    private List<String> budgetRecommendations = new ArrayList<>();
    private List<String> improvementSuggestions = new ArrayList<>();
    private Map<String, Double> performanceMetrics = new HashMap<>();

    public String getOverallSummary() {
        return overallSummary;
    }

    public void setOverallSummary(String overallSummary) {
        this.overallSummary = overallSummary;
    }

    public Map<String, Integer> getCategoryDistribution() {
        return categoryDistribution;
    }

    public void setCategoryDistribution(Map<String, Integer> categoryDistribution) {
        this.categoryDistribution = categoryDistribution;
    }

    public Map<String, Integer> getPriorityDistribution() {
        return priorityDistribution;
    }

    public void setPriorityDistribution(Map<String, Integer> priorityDistribution) {
        this.priorityDistribution = priorityDistribution;
    }

    public List<String> getTopIssues() {
        return topIssues;
    }

    public void setTopIssues(List<String> topIssues) {
        this.topIssues = topIssues;
    }

    public List<String> getBudgetRecommendations() {
        return budgetRecommendations;
    }

    public void setBudgetRecommendations(List<String> budgetRecommendations) {
        this.budgetRecommendations = budgetRecommendations;
    }

    public List<String> getImprovementSuggestions() {
        return improvementSuggestions;
    }

    public void setImprovementSuggestions(List<String> improvementSuggestions) {
        this.improvementSuggestions = improvementSuggestions;
    }

    public Map<String, Double> getPerformanceMetrics() {
        return performanceMetrics;
    }

    public void setPerformanceMetrics(Map<String, Double> performanceMetrics) {
        this.performanceMetrics = performanceMetrics;
    }

    @Override
    public String toString() {
        return (
            "OpenAIDashboardDTO{" +
            "overallSummary='" +
            overallSummary +
            '\'' +
            ", categoryDistribution=" +
            categoryDistribution +
            ", priorityDistribution=" +
            priorityDistribution +
            ", topIssues=" +
            topIssues +
            ", budgetRecommendations=" +
            budgetRecommendations +
            ", improvementSuggestions=" +
            improvementSuggestions +
            ", performanceMetrics=" +
            performanceMetrics +
            '}'
        );
    }
}
