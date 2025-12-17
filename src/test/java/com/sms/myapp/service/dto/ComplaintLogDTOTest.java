package com.sms.myapp.service.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.sms.myapp.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class ComplaintLogDTOTest {

    @Test
    void dtoEqualsVerifier() throws Exception {
        TestUtil.equalsVerifier(ComplaintLogDTO.class);
        ComplaintLogDTO complaintLogDTO1 = new ComplaintLogDTO();
        complaintLogDTO1.setId(1L);
        ComplaintLogDTO complaintLogDTO2 = new ComplaintLogDTO();
        assertThat(complaintLogDTO1).isNotEqualTo(complaintLogDTO2);
        complaintLogDTO2.setId(complaintLogDTO1.getId());
        assertThat(complaintLogDTO1).isEqualTo(complaintLogDTO2);
        complaintLogDTO2.setId(2L);
        assertThat(complaintLogDTO1).isNotEqualTo(complaintLogDTO2);
        complaintLogDTO1.setId(null);
        assertThat(complaintLogDTO1).isNotEqualTo(complaintLogDTO2);
    }
}
