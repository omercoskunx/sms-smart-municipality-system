package com.sms.myapp.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

/**
 * Şikayet memnuniyet değerlendirmesi entity sınıfı.
 */
@Entity
@Table(name = "satisfaction")
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE)
public class Satisfaction implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @Column(name = "rating")
    private Integer rating;

    @Column(name = "comments")
    private String comments;

    @Column(name = "submission_date")
    private Instant submissionDate;

    @ManyToOne
    @JsonIgnoreProperties(value = { "category", "region", "user", "assignedEmployee", "satisfactions" }, allowSetters = true)
    private Complaint complaint;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Satisfaction id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getRating() {
        return this.rating;
    }

    public Satisfaction rating(Integer rating) {
        this.setRating(rating);
        return this;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public String getComments() {
        return this.comments;
    }

    public Satisfaction comments(String comments) {
        this.setComments(comments);
        return this;
    }

    public void setComments(String comments) {
        this.comments = comments;
    }

    public Instant getSubmissionDate() {
        return this.submissionDate;
    }

    public Satisfaction submissionDate(Instant submissionDate) {
        this.setSubmissionDate(submissionDate);
        return this;
    }

    public void setSubmissionDate(Instant submissionDate) {
        this.submissionDate = submissionDate;
    }

    public Complaint getComplaint() {
        return this.complaint;
    }

    public void setComplaint(Complaint complaint) {
        this.complaint = complaint;
    }

    public Satisfaction complaint(Complaint complaint) {
        this.setComplaint(complaint);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Satisfaction)) {
            return false;
        }
        return id != null && id.equals(((Satisfaction) o).id);
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Satisfaction{" +
            "id=" + getId() +
            ", rating=" + getRating() +
            ", comments='" + getComments() + "'" +
            ", submissionDate='" + getSubmissionDate() + "'" +
            "}";
    }
}
