package com.sms.myapp.domain;

import static com.sms.myapp.domain.ComplaintLogTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.sms.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ComplaintLogTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(ComplaintLog.class);
        ComplaintLog complaintLog1 = getComplaintLogSample1();
        ComplaintLog complaintLog2 = new ComplaintLog();
        assertThat(complaintLog1).isNotEqualTo(complaintLog2);

        complaintLog2.setId(complaintLog1.getId());
        assertThat(complaintLog1).isEqualTo(complaintLog2);

        complaintLog2 = getComplaintLogSample2();
        assertThat(complaintLog1).isNotEqualTo(complaintLog2);
    }
}
