package com.sms.myapp.domain;

import static com.sms.myapp.domain.CategoryTestSamples.*;
import static com.sms.myapp.domain.ComplaintTestSamples.*;
import static com.sms.myapp.domain.EmployeeTestSamples.*;
import static com.sms.myapp.domain.RegionTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.sms.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ComplaintTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Complaint.class);
        Complaint complaint1 = getComplaintSample1();
        Complaint complaint2 = new Complaint();
        assertThat(complaint1).isNotEqualTo(complaint2);

        complaint2.setId(complaint1.getId());
        assertThat(complaint1).isEqualTo(complaint2);

        complaint2 = getComplaintSample2();
        assertThat(complaint1).isNotEqualTo(complaint2);
    }

    @Test
    void categoryTest() {
        Complaint complaint = getComplaintRandomSampleGenerator();
        Category categoryBack = getCategoryRandomSampleGenerator();

        complaint.setCategory(categoryBack);
        assertThat(complaint.getCategory()).isEqualTo(categoryBack);

        complaint.category(null);
        assertThat(complaint.getCategory()).isNull();
    }

    @Test
    void regionTest() {
        Complaint complaint = getComplaintRandomSampleGenerator();
        Region regionBack = getRegionRandomSampleGenerator();

        complaint.setRegion(regionBack);
        assertThat(complaint.getRegion()).isEqualTo(regionBack);

        complaint.region(null);
        assertThat(complaint.getRegion()).isNull();
    }

    @Test
    void assignedEmployeeTest() {
        Complaint complaint = getComplaintRandomSampleGenerator();
        Employee employeeBack = getEmployeeRandomSampleGenerator();

        complaint.setAssignedEmployee(employeeBack);
        assertThat(complaint.getAssignedEmployee()).isEqualTo(employeeBack);

        complaint.assignedEmployee(null);
        assertThat(complaint.getAssignedEmployee()).isNull();
    }
}
