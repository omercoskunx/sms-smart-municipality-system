package com.sms.myapp.web.rest;

import static com.sms.myapp.domain.ComplaintLogAsserts.*;
import static com.sms.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sms.myapp.IntegrationTest;
import com.sms.myapp.domain.ComplaintLog;
import com.sms.myapp.domain.enumeration.Status;
import com.sms.myapp.domain.enumeration.Status;
import com.sms.myapp.repository.ComplaintLogRepository;
import com.sms.myapp.service.dto.ComplaintLogDTO;
import com.sms.myapp.service.mapper.ComplaintLogMapper;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link ComplaintLogResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class ComplaintLogResourceIT {

    private static final Status DEFAULT_OLD_STATUS = Status.PENDING;
    private static final Status UPDATED_OLD_STATUS = Status.IN_PROGRESS;

    private static final Status DEFAULT_NEW_STATUS = Status.PENDING;
    private static final Status UPDATED_NEW_STATUS = Status.IN_PROGRESS;

    private static final String DEFAULT_OLD_ASSIGNED_EMPLOYEE = "AAAAAAAAAA";
    private static final String UPDATED_OLD_ASSIGNED_EMPLOYEE = "BBBBBBBBBB";

    private static final String DEFAULT_NEW_ASSIGNED_EMPLOYEE = "AAAAAAAAAA";
    private static final String UPDATED_NEW_ASSIGNED_EMPLOYEE = "BBBBBBBBBB";

    private static final String DEFAULT_COMMENT = "AAAAAAAAAA";
    private static final String UPDATED_COMMENT = "BBBBBBBBBB";

    private static final Instant DEFAULT_CHANGE_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CHANGE_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_CHANGED_BY = "AAAAAAAAAA";
    private static final String UPDATED_CHANGED_BY = "BBBBBBBBBB";

    private static final String ENTITY_API_URL = "/api/complaint-logs";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ComplaintLogRepository complaintLogRepository;

    @Autowired
    private ComplaintLogMapper complaintLogMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restComplaintLogMockMvc;

    private ComplaintLog complaintLog;

    private ComplaintLog insertedComplaintLog;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ComplaintLog createEntity() {
        return new ComplaintLog()
            .oldStatus(DEFAULT_OLD_STATUS)
            .newStatus(DEFAULT_NEW_STATUS)
            .oldAssignedEmployee(DEFAULT_OLD_ASSIGNED_EMPLOYEE)
            .newAssignedEmployee(DEFAULT_NEW_ASSIGNED_EMPLOYEE)
            .comment(DEFAULT_COMMENT)
            .changeDate(DEFAULT_CHANGE_DATE)
            .changedBy(DEFAULT_CHANGED_BY);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static ComplaintLog createUpdatedEntity() {
        return new ComplaintLog()
            .oldStatus(UPDATED_OLD_STATUS)
            .newStatus(UPDATED_NEW_STATUS)
            .oldAssignedEmployee(UPDATED_OLD_ASSIGNED_EMPLOYEE)
            .newAssignedEmployee(UPDATED_NEW_ASSIGNED_EMPLOYEE)
            .comment(UPDATED_COMMENT)
            .changeDate(UPDATED_CHANGE_DATE)
            .changedBy(UPDATED_CHANGED_BY);
    }

    @BeforeEach
    public void initTest() {
        complaintLog = createEntity();
    }

    @AfterEach
    public void cleanup() {
        if (insertedComplaintLog != null) {
            complaintLogRepository.delete(insertedComplaintLog);
            insertedComplaintLog = null;
        }
    }

    @Test
    @Transactional
    void createComplaintLog() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the ComplaintLog
        ComplaintLogDTO complaintLogDTO = complaintLogMapper.toDto(complaintLog);
        var returnedComplaintLogDTO = om.readValue(
            restComplaintLogMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(complaintLogDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ComplaintLogDTO.class
        );

        // Validate the ComplaintLog in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedComplaintLog = complaintLogMapper.toEntity(returnedComplaintLogDTO);
        assertComplaintLogUpdatableFieldsEquals(returnedComplaintLog, getPersistedComplaintLog(returnedComplaintLog));

        insertedComplaintLog = returnedComplaintLog;
    }

    @Test
    @Transactional
    void createComplaintLogWithExistingId() throws Exception {
        // Create the ComplaintLog with an existing ID
        complaintLog.setId(1L);
        ComplaintLogDTO complaintLogDTO = complaintLogMapper.toDto(complaintLog);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restComplaintLogMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(complaintLogDTO)))
            .andExpect(status().isBadRequest());

        // Validate the ComplaintLog in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkOldStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        complaintLog.setOldStatus(null);

        // Create the ComplaintLog, which fails.
        ComplaintLogDTO complaintLogDTO = complaintLogMapper.toDto(complaintLog);

        restComplaintLogMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(complaintLogDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkNewStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        complaintLog.setNewStatus(null);

        // Create the ComplaintLog, which fails.
        ComplaintLogDTO complaintLogDTO = complaintLogMapper.toDto(complaintLog);

        restComplaintLogMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(complaintLogDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkChangedByIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        complaintLog.setChangedBy(null);

        // Create the ComplaintLog, which fails.
        ComplaintLogDTO complaintLogDTO = complaintLogMapper.toDto(complaintLog);

        restComplaintLogMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(complaintLogDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllComplaintLogs() throws Exception {
        // Initialize the database
        insertedComplaintLog = complaintLogRepository.saveAndFlush(complaintLog);

        // Get all the complaintLogList
        restComplaintLogMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(complaintLog.getId().intValue())))
            .andExpect(jsonPath("$.[*].oldStatus").value(hasItem(DEFAULT_OLD_STATUS.toString())))
            .andExpect(jsonPath("$.[*].newStatus").value(hasItem(DEFAULT_NEW_STATUS.toString())))
            .andExpect(jsonPath("$.[*].oldAssignedEmployee").value(hasItem(DEFAULT_OLD_ASSIGNED_EMPLOYEE)))
            .andExpect(jsonPath("$.[*].newAssignedEmployee").value(hasItem(DEFAULT_NEW_ASSIGNED_EMPLOYEE)))
            .andExpect(jsonPath("$.[*].comment").value(hasItem(DEFAULT_COMMENT)))
            .andExpect(jsonPath("$.[*].changeDate").value(hasItem(DEFAULT_CHANGE_DATE.toString())))
            .andExpect(jsonPath("$.[*].changedBy").value(hasItem(DEFAULT_CHANGED_BY)));
    }

    @Test
    @Transactional
    void getComplaintLog() throws Exception {
        // Initialize the database
        insertedComplaintLog = complaintLogRepository.saveAndFlush(complaintLog);

        // Get the complaintLog
        restComplaintLogMockMvc
            .perform(get(ENTITY_API_URL_ID, complaintLog.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(complaintLog.getId().intValue()))
            .andExpect(jsonPath("$.oldStatus").value(DEFAULT_OLD_STATUS.toString()))
            .andExpect(jsonPath("$.newStatus").value(DEFAULT_NEW_STATUS.toString()))
            .andExpect(jsonPath("$.oldAssignedEmployee").value(DEFAULT_OLD_ASSIGNED_EMPLOYEE))
            .andExpect(jsonPath("$.newAssignedEmployee").value(DEFAULT_NEW_ASSIGNED_EMPLOYEE))
            .andExpect(jsonPath("$.comment").value(DEFAULT_COMMENT))
            .andExpect(jsonPath("$.changeDate").value(DEFAULT_CHANGE_DATE.toString()))
            .andExpect(jsonPath("$.changedBy").value(DEFAULT_CHANGED_BY));
    }

    @Test
    @Transactional
    void getNonExistingComplaintLog() throws Exception {
        // Get the complaintLog
        restComplaintLogMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingComplaintLog() throws Exception {
        // Initialize the database
        insertedComplaintLog = complaintLogRepository.saveAndFlush(complaintLog);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the complaintLog
        ComplaintLog updatedComplaintLog = complaintLogRepository.findById(complaintLog.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedComplaintLog are not directly saved in db
        em.detach(updatedComplaintLog);
        updatedComplaintLog
            .oldStatus(UPDATED_OLD_STATUS)
            .newStatus(UPDATED_NEW_STATUS)
            .oldAssignedEmployee(UPDATED_OLD_ASSIGNED_EMPLOYEE)
            .newAssignedEmployee(UPDATED_NEW_ASSIGNED_EMPLOYEE)
            .comment(UPDATED_COMMENT)
            .changeDate(UPDATED_CHANGE_DATE)
            .changedBy(UPDATED_CHANGED_BY);
        ComplaintLogDTO complaintLogDTO = complaintLogMapper.toDto(updatedComplaintLog);

        restComplaintLogMockMvc
            .perform(
                put(ENTITY_API_URL_ID, complaintLogDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(complaintLogDTO))
            )
            .andExpect(status().isOk());

        // Validate the ComplaintLog in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedComplaintLogToMatchAllProperties(updatedComplaintLog);
    }

    @Test
    @Transactional
    void putNonExistingComplaintLog() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        complaintLog.setId(longCount.incrementAndGet());

        // Create the ComplaintLog
        ComplaintLogDTO complaintLogDTO = complaintLogMapper.toDto(complaintLog);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restComplaintLogMockMvc
            .perform(
                put(ENTITY_API_URL_ID, complaintLogDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(complaintLogDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ComplaintLog in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchComplaintLog() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        complaintLog.setId(longCount.incrementAndGet());

        // Create the ComplaintLog
        ComplaintLogDTO complaintLogDTO = complaintLogMapper.toDto(complaintLog);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restComplaintLogMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(complaintLogDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ComplaintLog in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamComplaintLog() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        complaintLog.setId(longCount.incrementAndGet());

        // Create the ComplaintLog
        ComplaintLogDTO complaintLogDTO = complaintLogMapper.toDto(complaintLog);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restComplaintLogMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(complaintLogDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ComplaintLog in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateComplaintLogWithPatch() throws Exception {
        // Initialize the database
        insertedComplaintLog = complaintLogRepository.saveAndFlush(complaintLog);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the complaintLog using partial update
        ComplaintLog partialUpdatedComplaintLog = new ComplaintLog();
        partialUpdatedComplaintLog.setId(complaintLog.getId());

        partialUpdatedComplaintLog
            .newAssignedEmployee(UPDATED_NEW_ASSIGNED_EMPLOYEE)
            .comment(UPDATED_COMMENT)
            .changedBy(UPDATED_CHANGED_BY);

        restComplaintLogMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedComplaintLog.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedComplaintLog))
            )
            .andExpect(status().isOk());

        // Validate the ComplaintLog in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertComplaintLogUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedComplaintLog, complaintLog),
            getPersistedComplaintLog(complaintLog)
        );
    }

    @Test
    @Transactional
    void fullUpdateComplaintLogWithPatch() throws Exception {
        // Initialize the database
        insertedComplaintLog = complaintLogRepository.saveAndFlush(complaintLog);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the complaintLog using partial update
        ComplaintLog partialUpdatedComplaintLog = new ComplaintLog();
        partialUpdatedComplaintLog.setId(complaintLog.getId());

        partialUpdatedComplaintLog
            .oldStatus(UPDATED_OLD_STATUS)
            .newStatus(UPDATED_NEW_STATUS)
            .oldAssignedEmployee(UPDATED_OLD_ASSIGNED_EMPLOYEE)
            .newAssignedEmployee(UPDATED_NEW_ASSIGNED_EMPLOYEE)
            .comment(UPDATED_COMMENT)
            .changeDate(UPDATED_CHANGE_DATE)
            .changedBy(UPDATED_CHANGED_BY);

        restComplaintLogMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedComplaintLog.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedComplaintLog))
            )
            .andExpect(status().isOk());

        // Validate the ComplaintLog in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertComplaintLogUpdatableFieldsEquals(partialUpdatedComplaintLog, getPersistedComplaintLog(partialUpdatedComplaintLog));
    }

    @Test
    @Transactional
    void patchNonExistingComplaintLog() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        complaintLog.setId(longCount.incrementAndGet());

        // Create the ComplaintLog
        ComplaintLogDTO complaintLogDTO = complaintLogMapper.toDto(complaintLog);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restComplaintLogMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, complaintLogDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(complaintLogDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ComplaintLog in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchComplaintLog() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        complaintLog.setId(longCount.incrementAndGet());

        // Create the ComplaintLog
        ComplaintLogDTO complaintLogDTO = complaintLogMapper.toDto(complaintLog);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restComplaintLogMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(complaintLogDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the ComplaintLog in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamComplaintLog() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        complaintLog.setId(longCount.incrementAndGet());

        // Create the ComplaintLog
        ComplaintLogDTO complaintLogDTO = complaintLogMapper.toDto(complaintLog);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restComplaintLogMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(complaintLogDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the ComplaintLog in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteComplaintLog() throws Exception {
        // Initialize the database
        insertedComplaintLog = complaintLogRepository.saveAndFlush(complaintLog);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the complaintLog
        restComplaintLogMockMvc
            .perform(delete(ENTITY_API_URL_ID, complaintLog.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return complaintLogRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected ComplaintLog getPersistedComplaintLog(ComplaintLog complaintLog) {
        return complaintLogRepository.findById(complaintLog.getId()).orElseThrow();
    }

    protected void assertPersistedComplaintLogToMatchAllProperties(ComplaintLog expectedComplaintLog) {
        assertComplaintLogAllPropertiesEquals(expectedComplaintLog, getPersistedComplaintLog(expectedComplaintLog));
    }

    protected void assertPersistedComplaintLogToMatchUpdatableProperties(ComplaintLog expectedComplaintLog) {
        assertComplaintLogAllUpdatablePropertiesEquals(expectedComplaintLog, getPersistedComplaintLog(expectedComplaintLog));
    }
}
