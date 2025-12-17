package com.sms.myapp.web.rest;

import static com.sms.myapp.domain.ComplaintAsserts.*;
import static com.sms.myapp.web.rest.TestUtil.createUpdateProxyForBean;
import static com.sms.myapp.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sms.myapp.IntegrationTest;
import com.sms.myapp.domain.Complaint;
import com.sms.myapp.domain.enumeration.Priority;
import com.sms.myapp.domain.enumeration.Status;
import com.sms.myapp.repository.ComplaintRepository;
import com.sms.myapp.repository.UserRepository;
import com.sms.myapp.service.ComplaintService;
import com.sms.myapp.service.dto.ComplaintDTO;
import com.sms.myapp.service.mapper.ComplaintMapper;
import com.sms.myapp.web.rest.TestUtil;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link ComplaintResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class ComplaintResourceIT {

    private static final String DEFAULT_TITLE = "AAAAAAAAAA";
    private static final String UPDATED_TITLE = "BBBBBBBBBB";

    private static final String DEFAULT_DESCRIPTION = "AAAAAAAAAA";
    private static final String UPDATED_DESCRIPTION = "BBBBBBBBBB";

    private static final Status DEFAULT_STATUS = Status.PENDING;
    private static final Status UPDATED_STATUS = Status.IN_PROGRESS;

    private static final Priority DEFAULT_PRIORITY = Priority.HIGH;
    private static final Priority UPDATED_PRIORITY = Priority.MEDIUM;

    private static final Instant DEFAULT_CREATED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final Instant DEFAULT_LAST_MODIFIED_DATE = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_LAST_MODIFIED_DATE = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String DEFAULT_NEIGHBORHOOD = "AAAAAAAAAA";
    private static final String UPDATED_NEIGHBORHOOD = "BBBBBBBBBB";

    private static final BigDecimal DEFAULT_LATITUDE = new BigDecimal(1);
    private static final BigDecimal UPDATED_LATITUDE = new BigDecimal(2);

    private static final BigDecimal DEFAULT_LONGITUDE = new BigDecimal(1);
    private static final BigDecimal UPDATED_LONGITUDE = new BigDecimal(2);

    private static final String ENTITY_API_URL = "/api/complaints";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ComplaintRepository complaintRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private ComplaintRepository complaintRepositoryMock;

    @Autowired
    private ComplaintMapper complaintMapper;

    @Mock
    private ComplaintService complaintServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restComplaintMockMvc;

    private Complaint complaint;

    private Complaint insertedComplaint;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Complaint createEntity() {
        return new Complaint()
            .title(DEFAULT_TITLE)
            .description(DEFAULT_DESCRIPTION)
            .status(DEFAULT_STATUS)
            .priority(DEFAULT_PRIORITY)
            .createdDate(DEFAULT_CREATED_DATE)
            .lastModifiedDate(DEFAULT_LAST_MODIFIED_DATE)
            .neighborhood(DEFAULT_NEIGHBORHOOD)
            .latitude(DEFAULT_LATITUDE)
            .longitude(DEFAULT_LONGITUDE);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Complaint createUpdatedEntity() {
        return new Complaint()
            .title(UPDATED_TITLE)
            .description(UPDATED_DESCRIPTION)
            .status(UPDATED_STATUS)
            .priority(UPDATED_PRIORITY)
            .createdDate(UPDATED_CREATED_DATE)
            .lastModifiedDate(UPDATED_LAST_MODIFIED_DATE)
            .neighborhood(UPDATED_NEIGHBORHOOD)
            .latitude(UPDATED_LATITUDE)
            .longitude(UPDATED_LONGITUDE);
    }

    @BeforeEach
    public void initTest() {
        complaint = createEntity();
    }

    @AfterEach
    public void cleanup() {
        if (insertedComplaint != null) {
            complaintRepository.delete(insertedComplaint);
            insertedComplaint = null;
        }
    }

    @Test
    @Transactional
    void createComplaint() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Complaint
        ComplaintDTO complaintDTO = complaintMapper.toDto(complaint);
        var returnedComplaintDTO = om.readValue(
            restComplaintMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(complaintDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ComplaintDTO.class
        );

        // Validate the Complaint in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedComplaint = complaintMapper.toEntity(returnedComplaintDTO);
        assertComplaintUpdatableFieldsEquals(returnedComplaint, getPersistedComplaint(returnedComplaint));

        insertedComplaint = returnedComplaint;
    }

    @Test
    @Transactional
    void createComplaintWithExistingId() throws Exception {
        // Create the Complaint with an existing ID
        complaint.setId(1L);
        ComplaintDTO complaintDTO = complaintMapper.toDto(complaint);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restComplaintMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(complaintDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Complaint in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkTitleIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        complaint.setTitle(null);

        // Create the Complaint, which fails.
        ComplaintDTO complaintDTO = complaintMapper.toDto(complaint);

        restComplaintMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(complaintDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        complaint.setStatus(null);

        // Create the Complaint, which fails.
        ComplaintDTO complaintDTO = complaintMapper.toDto(complaint);

        restComplaintMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(complaintDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkPriorityIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        complaint.setPriority(null);

        // Create the Complaint, which fails.
        ComplaintDTO complaintDTO = complaintMapper.toDto(complaint);

        restComplaintMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(complaintDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkCreatedDateIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        complaint.setCreatedDate(null);

        // Create the Complaint, which fails.
        ComplaintDTO complaintDTO = complaintMapper.toDto(complaint);

        restComplaintMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(complaintDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkLastModifiedDateIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        complaint.setLastModifiedDate(null);

        // Create the Complaint, which fails.
        ComplaintDTO complaintDTO = complaintMapper.toDto(complaint);

        restComplaintMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(complaintDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkNeighborhoodIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        complaint.setNeighborhood(null);

        // Create the Complaint, which fails.
        ComplaintDTO complaintDTO = complaintMapper.toDto(complaint);

        restComplaintMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(complaintDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllComplaints() throws Exception {
        // Initialize the database
        insertedComplaint = complaintRepository.saveAndFlush(complaint);

        // Get all the complaintList
        restComplaintMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(complaint.getId().intValue())))
            .andExpect(jsonPath("$.[*].title").value(hasItem(DEFAULT_TITLE)))
            .andExpect(jsonPath("$.[*].description").value(hasItem(DEFAULT_DESCRIPTION)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].priority").value(hasItem(DEFAULT_PRIORITY.toString())))
            .andExpect(jsonPath("$.[*].createdDate").value(hasItem(DEFAULT_CREATED_DATE.toString())))
            .andExpect(jsonPath("$.[*].lastModifiedDate").value(hasItem(DEFAULT_LAST_MODIFIED_DATE.toString())))
            .andExpect(jsonPath("$.[*].neighborhood").value(hasItem(DEFAULT_NEIGHBORHOOD)))
            .andExpect(jsonPath("$.[*].latitude").value(hasItem(sameNumber(DEFAULT_LATITUDE))))
            .andExpect(jsonPath("$.[*].longitude").value(hasItem(sameNumber(DEFAULT_LONGITUDE))));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllComplaintsWithEagerRelationshipsIsEnabled() throws Exception {
        when(complaintServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restComplaintMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(complaintServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllComplaintsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(complaintServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restComplaintMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(complaintRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getComplaint() throws Exception {
        // Initialize the database
        insertedComplaint = complaintRepository.saveAndFlush(complaint);

        // Get the complaint
        restComplaintMockMvc
            .perform(get(ENTITY_API_URL_ID, complaint.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(complaint.getId().intValue()))
            .andExpect(jsonPath("$.title").value(DEFAULT_TITLE))
            .andExpect(jsonPath("$.description").value(DEFAULT_DESCRIPTION))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.priority").value(DEFAULT_PRIORITY.toString()))
            .andExpect(jsonPath("$.createdDate").value(DEFAULT_CREATED_DATE.toString()))
            .andExpect(jsonPath("$.lastModifiedDate").value(DEFAULT_LAST_MODIFIED_DATE.toString()))
            .andExpect(jsonPath("$.neighborhood").value(DEFAULT_NEIGHBORHOOD))
            .andExpect(jsonPath("$.latitude").value(sameNumber(DEFAULT_LATITUDE)))
            .andExpect(jsonPath("$.longitude").value(sameNumber(DEFAULT_LONGITUDE)));
    }

    @Test
    @Transactional
    void getNonExistingComplaint() throws Exception {
        // Get the complaint
        restComplaintMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingComplaint() throws Exception {
        // Initialize the database
        insertedComplaint = complaintRepository.saveAndFlush(complaint);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the complaint
        Complaint updatedComplaint = complaintRepository.findById(complaint.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedComplaint are not directly saved in db
        em.detach(updatedComplaint);
        updatedComplaint
            .title(UPDATED_TITLE)
            .description(UPDATED_DESCRIPTION)
            .status(UPDATED_STATUS)
            .priority(UPDATED_PRIORITY)
            .createdDate(UPDATED_CREATED_DATE)
            .lastModifiedDate(UPDATED_LAST_MODIFIED_DATE)
            .neighborhood(UPDATED_NEIGHBORHOOD)
            .latitude(UPDATED_LATITUDE)
            .longitude(UPDATED_LONGITUDE);
        ComplaintDTO complaintDTO = complaintMapper.toDto(updatedComplaint);

        restComplaintMockMvc
            .perform(
                put(ENTITY_API_URL_ID, complaintDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(complaintDTO))
            )
            .andExpect(status().isOk());

        // Validate the Complaint in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedComplaintToMatchAllProperties(updatedComplaint);
    }

    @Test
    @Transactional
    void putNonExistingComplaint() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        complaint.setId(longCount.incrementAndGet());

        // Create the Complaint
        ComplaintDTO complaintDTO = complaintMapper.toDto(complaint);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restComplaintMockMvc
            .perform(
                put(ENTITY_API_URL_ID, complaintDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(complaintDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Complaint in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchComplaint() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        complaint.setId(longCount.incrementAndGet());

        // Create the Complaint
        ComplaintDTO complaintDTO = complaintMapper.toDto(complaint);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restComplaintMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(complaintDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Complaint in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamComplaint() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        complaint.setId(longCount.incrementAndGet());

        // Create the Complaint
        ComplaintDTO complaintDTO = complaintMapper.toDto(complaint);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restComplaintMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(complaintDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Complaint in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateComplaintWithPatch() throws Exception {
        // Initialize the database
        insertedComplaint = complaintRepository.saveAndFlush(complaint);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the complaint using partial update
        Complaint partialUpdatedComplaint = new Complaint();
        partialUpdatedComplaint.setId(complaint.getId());

        partialUpdatedComplaint
            .title(UPDATED_TITLE)
            .createdDate(UPDATED_CREATED_DATE)
            .lastModifiedDate(UPDATED_LAST_MODIFIED_DATE)
            .latitude(UPDATED_LATITUDE)
            .longitude(UPDATED_LONGITUDE);

        restComplaintMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedComplaint.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedComplaint))
            )
            .andExpect(status().isOk());

        // Validate the Complaint in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertComplaintUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedComplaint, complaint),
            getPersistedComplaint(complaint)
        );
    }

    @Test
    @Transactional
    void fullUpdateComplaintWithPatch() throws Exception {
        // Initialize the database
        insertedComplaint = complaintRepository.saveAndFlush(complaint);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the complaint using partial update
        Complaint partialUpdatedComplaint = new Complaint();
        partialUpdatedComplaint.setId(complaint.getId());

        partialUpdatedComplaint
            .title(UPDATED_TITLE)
            .description(UPDATED_DESCRIPTION)
            .status(UPDATED_STATUS)
            .priority(UPDATED_PRIORITY)
            .createdDate(UPDATED_CREATED_DATE)
            .lastModifiedDate(UPDATED_LAST_MODIFIED_DATE)
            .neighborhood(UPDATED_NEIGHBORHOOD)
            .latitude(UPDATED_LATITUDE)
            .longitude(UPDATED_LONGITUDE);

        restComplaintMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedComplaint.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedComplaint))
            )
            .andExpect(status().isOk());

        // Validate the Complaint in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertComplaintUpdatableFieldsEquals(partialUpdatedComplaint, getPersistedComplaint(partialUpdatedComplaint));
    }

    @Test
    @Transactional
    void patchNonExistingComplaint() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        complaint.setId(longCount.incrementAndGet());

        // Create the Complaint
        ComplaintDTO complaintDTO = complaintMapper.toDto(complaint);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restComplaintMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, complaintDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(complaintDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Complaint in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchComplaint() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        complaint.setId(longCount.incrementAndGet());

        // Create the Complaint
        ComplaintDTO complaintDTO = complaintMapper.toDto(complaint);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restComplaintMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(complaintDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Complaint in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamComplaint() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        complaint.setId(longCount.incrementAndGet());

        // Create the Complaint
        ComplaintDTO complaintDTO = complaintMapper.toDto(complaint);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restComplaintMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(complaintDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Complaint in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteComplaint() throws Exception {
        // Initialize the database
        insertedComplaint = complaintRepository.saveAndFlush(complaint);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the complaint
        restComplaintMockMvc
            .perform(delete(ENTITY_API_URL_ID, complaint.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return complaintRepository.count();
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

    protected Complaint getPersistedComplaint(Complaint complaint) {
        return complaintRepository.findById(complaint.getId()).orElseThrow();
    }

    protected void assertPersistedComplaintToMatchAllProperties(Complaint expectedComplaint) {
        assertComplaintAllPropertiesEquals(expectedComplaint, getPersistedComplaint(expectedComplaint));
    }

    protected void assertPersistedComplaintToMatchUpdatableProperties(Complaint expectedComplaint) {
        assertComplaintAllUpdatablePropertiesEquals(expectedComplaint, getPersistedComplaint(expectedComplaint));
    }
}
