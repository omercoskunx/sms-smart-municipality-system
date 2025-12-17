package com.sms.myapp.service.dto;

import com.sms.myapp.domain.enumeration.Priority;
import java.io.Serializable;

/**
 * Yapay zeka tarafından şikayet analizi için kullanılan DTO.
 */
public class OpenAIAnalysisDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long categoryId;
    private String categoryName;
    private Priority priority;
    private String analysis;
    private Double confidenceScore;

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public String getAnalysis() {
        return analysis;
    }

    public void setAnalysis(String analysis) {
        this.analysis = analysis;
    }

    public Double getConfidenceScore() {
        return confidenceScore;
    }

    public void setConfidenceScore(Double confidenceScore) {
        this.confidenceScore = confidenceScore;
    }

    @Override
    public String toString() {
        return (
            "OpenAIAnalysisDTO{" +
            "categoryId=" +
            categoryId +
            ", categoryName='" +
            categoryName +
            '\'' +
            ", priority=" +
            priority +
            ", analysis='" +
            analysis +
            '\'' +
            ", confidenceScore=" +
            confidenceScore +
            '}'
        );
    }
}
