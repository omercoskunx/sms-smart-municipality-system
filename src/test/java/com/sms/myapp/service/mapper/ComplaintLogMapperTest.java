package com.sms.myapp.service.mapper;

import static com.sms.myapp.domain.ComplaintLogAsserts.*;
import static com.sms.myapp.domain.ComplaintLogTestSamples.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ComplaintLogMapperTest {

    private ComplaintLogMapper complaintLogMapper;

    @BeforeEach
    void setUp() {
        complaintLogMapper = new ComplaintLogMapperImpl();
    }

    @Test
    void shouldConvertToDtoAndBack() {
        var expected = getComplaintLogSample1();
        var actual = complaintLogMapper.toEntity(complaintLogMapper.toDto(expected));
        assertComplaintLogAllPropertiesEquals(expected, actual);
    }
}
