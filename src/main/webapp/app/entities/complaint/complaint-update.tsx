import React, { useEffect, useMemo, useState } from 'react';
import { Link, useNavigate, useParams, Navigate } from 'react-router-dom';
import { Button, Form, Spinner } from 'reactstrap';
import { ValidatedField, translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import { MapContainer, TileLayer, Marker, Popup, useMapEvents, useMap } from 'react-leaflet';
import L from 'leaflet';
import { FieldError, useForm } from 'react-hook-form';

import { convertDateTimeFromServer, convertDateTimeToServer, displayDefaultDateTime } from 'app/shared/util/date-utils';
import { useAppDispatch, useAppSelector } from 'app/config/store';
import { AUTHORITIES, LEAFLET_DEFAULT_ICON } from 'app/config/constants';
import { hasAnyAuthority } from 'app/shared/auth/private-route';
import { IComplaint } from 'app/shared/model/complaint.model';

import { getEntitiesWithEmployees } from 'app/entities/category/category.reducer';
import { getEntities as getRegions } from 'app/entities/region/region.reducer';
import { getEntities as getEmployees } from 'app/entities/employee/employee.reducer';
import { Status } from 'app/shared/model/enumerations/status.model';
import { Priority } from 'app/shared/model/enumerations/priority.model';
import { createEntity, getEntity, reset, updateEntity } from './complaint.reducer';
import { analyzeComplaint } from 'app/shared/services/openai.service';

// Leaflet icon compatibility fix
L.Icon.Default.imagePath = 'content/images/';

// Default map center coordinates
const sinopCenter = [42.0225, 35.1508];

// Retrieve neighborhood data via OpenStreetMap reverse geocoding
const fetchNeighborhood = async (lat, lng, setNeighborhood) => {
  try {
    // Query backend for closest region derived from stored neighborhoods
    const response = await fetch(`https://nominatim.openstreetmap.org/reverse?format=json&lat=${lat}&lon=${lng}&zoom=16`);
    const data = await response.json();

    console.warn('Reverse geocoding result:', data);

    // Try to extract the neighborhood from the address payload first
    let neighbourhood =
      data.address.neighbourhood ||
      data.address.suburb ||
      data.address.quarter ||
      data.address.residential ||
      data.address.village ||
      data.address.hamlet ||
      '';

    // If not available, strip the "Mahallesi" suffix from display_name entries
    if (!neighbourhood && data.display_name) {
      const displayParts = data.display_name.split(',').map(part => part.trim());
      // Search the first few fragments for the "Mahallesi" keyword
      for (let i = 0; i < Math.min(3, displayParts.length); i++) {
        if (displayParts[i].includes('Mahallesi') || displayParts[i].includes('Mah.')) {
          neighbourhood = displayParts[i].replace(' Mahallesi', '').replace(' Mah.', '');
          break;
        }
      }
    }

    // Fall back to a default label if the neighborhood is still unknown
    if (!neighbourhood) {
      neighbourhood = 'Unknown neighborhood';
    }

    console.warn('Detected neighborhood name:', neighbourhood);
    setNeighborhood(neighbourhood);
  } catch (error) {
    console.error('Unable to resolve neighborhood info:', error);
    setNeighborhood('Unknown neighborhood');
  }
};

// Component that wires up click events on the map
const MapClickHandler = ({ onLocationSelect }) => {
  useMapEvents({
    click(e) {
      onLocationSelect(e.latlng);
    },
  });

  return null;
};

// Marker component for the selected point
const MarkerComponent = ({ markerPosition }) => {
  if (!markerPosition) return null;

  return (
    <Marker position={markerPosition}>
      <Popup>Selected location</Popup>
    </Marker>
  );
};

// Helper to find the nearest region
const findNearestRegion = (position, regions) => {
  if (!position || !regions || regions.length === 0) return null;

  let nearestRegion = null;
  let minDistance = Number.MAX_VALUE;

  regions.forEach(region => {
    if (region.latitude && region.longitude) {
      // Calculate distance with the Haversine formula
      const R = 6371; // Earth radius (km)
      const dLat = ((region.latitude - position.lat) * Math.PI) / 180;
      const dLon = ((region.longitude - position.lng) * Math.PI) / 180;
      const a =
        Math.sin(dLat / 2) * Math.sin(dLat / 2) +
        Math.cos((position.lat * Math.PI) / 180) * Math.cos((region.latitude * Math.PI) / 180) * Math.sin(dLon / 2) * Math.sin(dLon / 2);
      const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
      const distance = R * c;

      if (distance < minDistance) {
        minDistance = distance;
        nearestRegion = region;
      }
    }
  });

  return nearestRegion;
};

type ComplaintFormValues = {
  id?: number | string;
  title?: string;
  description?: string;
  status?: string;
  priority?: string;
  createdDate?: string;
  lastModifiedDate?: string;
  neighborhood?: string;
  category?: number | string;
  region?: number | string;
  user?: number | string;
  assignedEmployee?: number | string;
};

const resolveNumericInput = (value?: string | number | null) => {
  if (value === null || value === undefined || value === '') {
    return null;
  }
  return typeof value === 'string' ? parseInt(value, 10) : value;
};

export const ComplaintUpdate = () => {
  const dispatch = useAppDispatch();
  const navigate = useNavigate();
  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  // Leaflet specific state holders
  const [markerPosition, setMarkerPosition] = useState(null);
  const [neighborhood, setNeighborhood] = useState('');
  const [filteredEmployees, setFilteredEmployees] = useState([]);
  const [selectedCategory, setSelectedCategory] = useState(null);
  const [selectedRegion, setSelectedRegion] = useState(null);
  const [selectedEmployee, setSelectedEmployee] = useState(null);
  const [complaintDescription, setComplaintDescription] = useState('');
  const [aiCategoryLocked, setAiCategoryLocked] = useState(false);
  const aiAnalysis = useAppSelector(state => state.openai.analysisEntity);
  const aiLoading = useAppSelector(state => state.openai.loading);

  const categories = useAppSelector(state => state.category.entities);
  const regions = useAppSelector(state => state.region.entities);
  const employees = useAppSelector(state => state.employee.entities);
  const complaintEntity = useAppSelector(state => state.complaint.entity);
  const loading = useAppSelector(state => state.complaint.loading);
  const updating = useAppSelector(state => state.complaint.updating);
  const updateSuccess = useAppSelector(state => state.complaint.updateSuccess);
  const account = useAppSelector(state => state.authentication.account);
  const isAdmin = useAppSelector(state => hasAnyAuthority(state.authentication.account.authorities, [AUTHORITIES.ADMIN]));
  const isEmployee = useAppSelector(state => hasAnyAuthority(state.authentication.account.authorities, [AUTHORITIES.EMPLOYEE]));
  const statusValues = Object.keys(Status);
  const priorityValues = Object.keys(Priority);

  // Employees cannot create new complaints; they may only edit existing ones
  if ((isEmployee && isNew) || (isAdmin && isNew)) {
    return <Navigate to="/complaint" replace />;
  }

  // Employees are limited to complaints assigned to them
  if (isEmployee && !isNew && complaintEntity?.assignedEmployee?.id !== account.employee?.id) {
    return <Navigate to="/employee-panel" replace />;
  }

  const handleClose = () => {
    if (isEmployee) {
      navigate('/employee-panel');
    } else {
      dispatch(reset());
      navigate('/complaint');
    }
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }

    dispatch(getEntitiesWithEmployees());
    dispatch(getRegions({}));
    dispatch(getEmployees({}));
  }, []);

  // Handle location selection and bind neighborhood data
  const handleLocationSelect = location => {
    setMarkerPosition(location);

    // Find the nearest region for the chosen coordinates
    const nearest = findNearestRegion(location, regions);
    if (nearest) {
      console.warn('Auto-selected nearest region:', nearest.name);
      setSelectedRegion(nearest);

      // Remove the "Mahallesi" suffix and reuse as the neighborhood label
      const regionName = nearest.name.replace(' Mahallesi', '');
      setNeighborhood(regionName);
    } else {
      // If the region cannot be resolved, fetch neighborhood info from OpenStreetMap
      fetchNeighborhood(location.lat, location.lng, setNeighborhood);
    }
  };

  const applyCategorySelection = (categoryId?: number | null) => {
    if (!categoryId) {
      setSelectedCategory(null);
      setFilteredEmployees([]);
      setSelectedEmployee(null);
      return;
    }

    console.warn('Selected category ID:', categoryId);
    const category = categories.find(cat => cat.id === categoryId);
    console.warn('Resolved category:', category);
    setSelectedCategory(category || null);

    if (category) {
      const categoryEmployees = employees.filter(emp => emp.categories && emp.categories.some(cat => cat.id === category.id));
      console.warn('Employees linked to category:', categoryEmployees);

      if (categoryEmployees && categoryEmployees.length > 0) {
        setFilteredEmployees(categoryEmployees);
        const firstEmployee = categoryEmployees[0];
        console.warn('Automatic assignment picked:', firstEmployee.firstName, firstEmployee.lastName);
        setSelectedEmployee(firstEmployee);
      } else {
        console.warn('No employees available for category');
        setFilteredEmployees([]);
        setSelectedEmployee(null);
      }
    } else {
      setFilteredEmployees([]);
      setSelectedEmployee(null);
    }
  };

  // Handle category changes and auto-assign employees
  const handleCategoryChange = event => {
    const categoryId = parseInt(event.target.value, 10);
    const resolved = isNaN(categoryId) ? null : categoryId;
    applyCategorySelection(resolved);
    setValue('category', resolved ?? '');
    setAiCategoryLocked(false);
  };

  const handleRegionChange = event => {
    const resolvedId = resolveNumericInput(event.target.value);
    if (resolvedId) {
      const foundRegion = regions.find(region => region.id === resolvedId);
      setSelectedRegion(foundRegion || null);
    } else {
      setSelectedRegion(null);
    }
  };

  // When entity is loaded, hydrate map selections
  useEffect(() => {
    if (!isNew && complaintEntity?.latitude && complaintEntity?.longitude) {
      setMarkerPosition({ lat: complaintEntity.latitude, lng: complaintEntity.longitude });
      setNeighborhood(complaintEntity.neighborhood || '');
    }
    if (!isNew && complaintEntity?.description) {
      setComplaintDescription(complaintEntity.description);
    }
    if (isNew) {
      setComplaintDescription('');
    }

    // Prefill category, region, employee references
    if (!isNew && complaintEntity) {
      if (complaintEntity.category) {
        applyCategorySelection(complaintEntity.category.id);
      }
      if (complaintEntity.region) {
        setSelectedRegion(complaintEntity.region);
      }
      if (complaintEntity.assignedEmployee) {
        setSelectedEmployee(complaintEntity.assignedEmployee);
      }
    }
  }, [complaintEntity]);

  useEffect(() => {
    if (updateSuccess) {
      console.warn('Complaint processed successfully, redirecting...');
      setTimeout(() => {
        handleClose();
      }, 500);
    }
  }, [updateSuccess]);

  // Update neighborhood label when region changes
  useEffect(() => {
    if (selectedRegion && selectedRegion.name) {
      // Remove the "Mahallesi" suffix from the region name
      const regionName = selectedRegion.name.replace(' Mahallesi', '');
      setNeighborhood(regionName);
      console.warn('Neighborhood auto-updated from region:', regionName);
    }
  }, [selectedRegion]);

  const getUserLocation = () => {
    if (navigator.geolocation) {
      navigator.geolocation.getCurrentPosition(
        position => {
          const userLocation = {
            lat: position.coords.latitude,
            lng: position.coords.longitude,
          };
          setMarkerPosition(userLocation);

          // Pick nearest region to coordinates
          const nearest = findNearestRegion(userLocation, regions);
          if (nearest) {
            console.warn('Auto-selected nearest region:', nearest.name);
            setSelectedRegion(nearest);

            // Remove suffix from neighborhood label
            const regionName = nearest.name.replace(' Mahallesi', '');
            setNeighborhood(regionName);
          } else {
            // Fallback to OpenStreetMap if region cannot be resolved
            fetchNeighborhood(userLocation.lat, userLocation.lng, setNeighborhood);
          }
        },
        error => {
          console.error('Unable to get user location:', error);
          alert('Location could not be determined. Please verify browser permissions.');
        },
      );
    } else {
      alert('Your browser does not support geolocation.');
    }
  };

  const handleAnalyzeDescription = () => {
    if (!complaintDescription || complaintDescription.trim().length < 10) {
      alert('Please provide more details in the description before running the analysis.');
      return;
    }

    setAiCategoryLocked(false);
    dispatch(analyzeComplaint(complaintDescription));
  };

  const saveEntity = (values: ComplaintFormValues) => {
    console.warn('Submitting complaint form with values:', values);

    // Current timestamp formatted as backend expects
    const currentTimeFormatted = new Date().toISOString().replace('Z', '+0000');

    const resolvedPriority = values.priority ?? aiAnalysis?.priority ?? 'MEDIUM';
    const resolvedStatus = values.status ?? aiAnalysis?.suggestedStatus ?? 'PENDING';

    // Build an object payload from the form values
    const entity: any = {
      title: values.title,
      description: complaintDescription || values.description,
      status: resolvedStatus,
      priority: resolvedPriority,
      neighborhood: values.neighborhood || 'Not specified',
      // Append timestamps in backend's expected YYYY-MM-DDTHH:mm:ss.SSSZ format
      createdDate: currentTimeFormatted,
      lastModifiedDate: currentTimeFormatted,
    };

    // Attach coordinates if provided
    if (markerPosition) {
      entity.latitude = markerPosition.lat;
      entity.longitude = markerPosition.lng;
    }

    // Attach category and region references by ID
    const resolvedCategoryId = selectedCategory?.id ?? resolveNumericInput(values.category);
    if (resolvedCategoryId) {
      entity.category = { id: resolvedCategoryId };
    }

    const resolvedRegionId = selectedRegion?.id ?? resolveNumericInput(values.region);
    if (resolvedRegionId) {
      entity.region = { id: resolvedRegionId };
    }

    // Include the ID when updating an existing complaint
    if (!isNew && values.id) {
      entity.id = resolveNumericInput(values.id);
    }

    console.warn('Payload to be sent:', entity);

    try {
      if (isNew) {
        dispatch(createEntity(entity));
      } else {
        dispatch(updateEntity(entity));
      }
    } catch (error) {
      console.error('Entity save error:', error);
      alert('An error occurred while saving the complaint. Please try again.');
    }
  };

  const formDefaultValues = useMemo<ComplaintFormValues>(() => {
    // Helpful debug logging
    if (!isNew && complaintEntity) {
      console.warn('Existing complaint entity:', complaintEntity);
      console.warn('Existing complaint category:', complaintEntity.category);
    }

    const defaults: ComplaintFormValues = isNew
      ? {
          createdDate: displayDefaultDateTime(),
          lastModifiedDate: displayDefaultDateTime(),
          status: 'PENDING',
          priority: 'MEDIUM',
          neighborhood: '',
        }
      : {
          ...complaintEntity,
          createdDate: convertDateTimeFromServer(complaintEntity.createdDate),
          lastModifiedDate: convertDateTimeFromServer(complaintEntity.lastModifiedDate),
          category: complaintEntity?.category?.id,
          region: complaintEntity?.region?.id,
          user: complaintEntity?.user?.id,
          assignedEmployee: complaintEntity?.assignedEmployee?.id,
          neighborhood: complaintEntity?.neighborhood || '',
        };
    return defaults;
  }, [isNew, complaintEntity]);

  const {
    handleSubmit,
    register,
    reset: resetForm,
    setValue,
    formState: { errors, touchedFields, dirtyFields },
  } = useForm<ComplaintFormValues>({
    mode: 'onTouched',
    defaultValues: formDefaultValues,
  });

  useEffect(() => {
    if (aiAnalysis) {
      if (aiAnalysis.categoryId || aiAnalysis.categoryName) {
        const matchedCategory =
          categories.find(cat => aiAnalysis.categoryId && cat.id === aiAnalysis.categoryId) ||
          categories.find(
            cat => cat.name && aiAnalysis.categoryName && cat.name.trim().toLowerCase() === aiAnalysis.categoryName.trim().toLowerCase(),
          );
        if (matchedCategory) {
          applyCategorySelection(matchedCategory.id);
          setAiCategoryLocked(true);
        }
      }

      if (aiAnalysis.priority) {
        setValue('priority', aiAnalysis.priority);
      }

      if (aiAnalysis.suggestedStatus) {
        setValue('status', aiAnalysis.suggestedStatus);
      }
    }
  }, [aiAnalysis, categories, setValue]);

  useEffect(() => {
    resetForm(formDefaultValues);
  }, [formDefaultValues, resetForm]);

  useEffect(() => {
    setValue('neighborhood', neighborhood || '');
  }, [neighborhood, setValue]);

  useEffect(() => {
    if (selectedCategory?.id) {
      setValue('category', selectedCategory.id);
    } else {
      setValue('category', '');
    }
  }, [selectedCategory, setValue]);

  useEffect(() => {
    if (selectedRegion?.id) {
      setValue('region', selectedRegion.id);
    } else {
      setValue('region', '');
    }
  }, [selectedRegion, setValue]);

  const formTitle = isNew ? 'Create Complaint' : 'Edit Complaint';
  const modeTag = isNew ? 'New entry' : 'Update existing';
  const regionTag = selectedRegion?.name || 'Region pending';
  const assignmentTag = selectedEmployee ? `Assigned: ${selectedEmployee.firstName} ${selectedEmployee.lastName}` : 'Assignment pending';

  return (
    <div className="complaint-form-page">
      <div className="form-shell">
        <div className="form-hero card-panel">
          <div>
            <p className="form-eyebrow">Smart Municipality</p>
            <h1 id="smsApp.complaint.home.createOrEditLabel" data-cy="ComplaintCreateUpdateHeading">
              {formTitle}
              {isEmployee && ' (Employee Mode)'}
              {isAdmin && ' (Admin Mode)'}
            </h1>
            <p className="form-subtitle">
              {isNew
                ? 'Capture every detail up front so routing and SMS services can prioritize accurately.'
                : 'Adjust the complaint details, routing preferences, and metadata in one streamlined view.'}
            </p>
          </div>
          <div className="hero-meta">
            <span className="form-chip">{modeTag}</span>
            <span className="form-chip">{regionTag}</span>
            {(isAdmin || isEmployee) && <span className="form-chip">{assignmentTag}</span>}
          </div>
        </div>

        {loading ? (
          <div className="form-loading card-panel text-center">
            <Spinner color="primary" />
            <p className="mt-3">Loading complaint...</p>
          </div>
        ) : (
          <div className="form-body card-panel">
            <Form onSubmit={handleSubmit(saveEntity)}>
              {!isNew ? (
                <ValidatedField
                  name="id"
                  required
                  readOnly
                  id="complaint-id"
                  label="ID"
                  className="d-none"
                  validate={{ required: true }}
                  register={register}
                  error={errors.id}
                  isTouched={touchedFields.id}
                  isDirty={dirtyFields.id}
                />
              ) : null}
              <div className="form-grid">
                <section className="form-section">
                  <div className="section-heading">
                    <p>Overview</p>
                    <h3>Complaint Details</h3>
                    <span>Provide a clear subject and explain what happened.</span>
                  </div>
                  <div className="section-content two-column">
                    <div className="form-field">
                      <ValidatedField
                        label="Title"
                        id="complaint-title"
                        name="title"
                        data-cy="title"
                        type="text"
                        register={register}
                        error={errors.title}
                        isTouched={touchedFields.title}
                        isDirty={dirtyFields.title}
                        validate={{
                          required: { value: true, message: 'This field is required.' },
                        }}
                      />
                    </div>
                    <div className="form-field full">
                      <ValidatedField
                        label={translate('smsApp.complaint.description')}
                        id="complaint-description"
                        name="description"
                        data-cy="description"
                        type="textarea"
                        value={complaintDescription}
                        onChange={event => setComplaintDescription(event.target.value)}
                        register={register}
                        error={errors.description}
                        isTouched={touchedFields.description}
                        isDirty={dirtyFields.description}
                        validate={{
                          required: { value: true, message: translate('entity.validation.required') },
                        }}
                      />
                      <div className="analysis-toolbar">
                        <Button
                          color="primary"
                          type="button"
                          className="btn-form-primary"
                          onClick={handleAnalyzeDescription}
                          disabled={aiLoading}
                        >
                          {aiLoading ? (
                            <>
                              <FontAwesomeIcon icon="spinner" spin className="me-2" />
                              Analyzing with SMS...
                            </>
                          ) : (
                            <>
                              <FontAwesomeIcon icon="robot" className="me-2" />
                              Analyze with SMS
                            </>
                          )}
                        </Button>
                        {aiCategoryLocked && selectedCategory && (
                          <span className="analysis-lock">
                            <FontAwesomeIcon icon="lock" className="me-2" />
                            Category locked to {selectedCategory.name}
                          </span>
                        )}
                      </div>
                      {aiAnalysis && (
                        <div className="ai-summary card-panel">
                          <div>
                            <p>Suggested category</p>
                            <h5>{aiAnalysis.categoryName || 'Not detected'}</h5>
                          </div>
                          <div>
                            <p>Priority</p>
                            <h5>{aiAnalysis.priority || 'MEDIUM'}</h5>
                          </div>
                          {aiAnalysis.analysis && <p className="mb-0">{aiAnalysis.analysis}</p>}
                        </div>
                      )}
                    </div>
                  </div>
                </section>

                {(isAdmin || isEmployee) && (
                  <section className="form-section">
                    <div className="section-heading">
                      <p>Controls</p>
                      <h3>Status & Priority</h3>
                      <span>Fine-tune workflow attributes before dispatching crews.</span>
                    </div>
                    <div className="section-content three-column">
                      <div className="form-field">
                        <ValidatedField
                          label="Status"
                          id="complaint-status"
                          name="status"
                          data-cy="status"
                          type="select"
                          disabled={false}
                          register={register}
                          error={errors.status}
                          isTouched={touchedFields.status}
                          isDirty={dirtyFields.status}
                          validate={{
                            required: { value: true, message: 'Status selection is required.' },
                          }}
                        >
                          {statusValues.map(status => (
                            <option value={status} key={status}>
                              {status}
                            </option>
                          ))}
                        </ValidatedField>
                      </div>
                      <div className="form-field">
                        <ValidatedField
                          label="Priority"
                          id="complaint-priority"
                          name="priority"
                          data-cy="priority"
                          type="select"
                          disabled={false}
                          register={register}
                          error={errors.priority}
                          isTouched={touchedFields.priority}
                          isDirty={dirtyFields.priority}
                        >
                          {priorityValues.map(priority => (
                            <option value={priority} key={priority}>
                              {priority}
                            </option>
                          ))}
                        </ValidatedField>
                      </div>
                    </div>
                  </section>
                )}

                <section className="form-section">
                  <div className="section-heading">
                    <p>Routing</p>
                    <h3>Location & Assignment</h3>
                    <span>Lock the target neighborhood, region, and workforce ownership.</span>
                  </div>
                  <div className="section-content two-column">
                    <div className="form-field">
                      <ValidatedField
                        label="Neighborhood"
                        id="complaint-neighborhood"
                        name="neighborhood"
                        data-cy="neighborhood"
                        type="text"
                        value={neighborhood}
                        onChange={e => setNeighborhood(e.target.value)}
                        register={register}
                        error={errors.neighborhood}
                        isTouched={touchedFields.neighborhood}
                        isDirty={dirtyFields.neighborhood}
                        validate={{
                          required: { value: true, message: 'This field is required.' },
                        }}
                      />
                    </div>
                    <div className="form-field">
                      <ValidatedField
                        id="complaint-category"
                        name="category"
                        data-cy="category"
                        label="Category"
                        type="select"
                        onChange={handleCategoryChange}
                        disabled={aiCategoryLocked}
                        register={register}
                        error={errors.category}
                        isTouched={touchedFields.category}
                        isDirty={dirtyFields.category}
                        validate={{
                          required: { value: true, message: 'Category selection is required.' },
                        }}
                      >
                        <option value="" key="0">
                          Select a category
                        </option>
                        {categories
                          ? categories.map(otherEntity => (
                              <option value={otherEntity.id} key={otherEntity.id}>
                                {otherEntity.name}
                              </option>
                            ))
                          : null}
                      </ValidatedField>
                    </div>
                    <div className="form-field">
                      <ValidatedField
                        id="complaint-region"
                        name="region"
                        data-cy="region"
                        label="Region"
                        type="select"
                        disabled={false}
                        onChange={handleRegionChange}
                        register={register}
                        error={errors.region}
                        isTouched={touchedFields.region}
                        isDirty={dirtyFields.region}
                        validate={{
                          required: { value: true, message: 'Region selection is required.' },
                        }}
                      >
                        <option value="" key="0">
                          {selectedRegion ? selectedRegion.name : 'Select a region (auto-filled after choosing a location)'}
                        </option>
                        {regions
                          ? regions.map(otherEntity => (
                              <option value={otherEntity.id} key={otherEntity.id}>
                                {otherEntity.name}
                              </option>
                            ))
                          : null}
                      </ValidatedField>
                    </div>
                    {(isAdmin || isEmployee) && (
                      <div className="form-field">
                        <ValidatedField
                          id="complaint-assignedEmployee"
                          name="assignedEmployee"
                          data-cy="assignedEmployee"
                          label="Assigned Employee"
                          type="select"
                          disabled={(!isNew && (isAdmin || isEmployee)) || selectedEmployee !== null}
                          register={register}
                          error={errors.assignedEmployee}
                          isTouched={touchedFields.assignedEmployee}
                          isDirty={dirtyFields.assignedEmployee}
                        >
                          <option value="" key="0">
                            {selectedEmployee
                              ? `${selectedEmployee.firstName} ${selectedEmployee.lastName}`
                              : 'Select an employee (auto-filled by category)'}
                          </option>
                          {filteredEmployees.length > 0
                            ? filteredEmployees.map(employee => (
                                <option value={employee.id} key={employee.id}>
                                  {employee.firstName} {employee.lastName}
                                </option>
                              ))
                            : employees
                              ? employees.map(employee => (
                                  <option value={employee.id} key={employee.id}>
                                    {employee.firstName} {employee.lastName}
                                  </option>
                                ))
                              : null}
                        </ValidatedField>
                      </div>
                    )}
                  </div>
                </section>

                <section className="form-section map-section">
                  <div className="section-heading">
                    <p>Map</p>
                    <h3>Pinpoint the Issue</h3>
                    <span>Click on the map or use your location to auto-detect the neighborhood.</span>
                  </div>
                  <div className="section-content full">
                    <MapContainer
                      center={markerPosition || sinopCenter}
                      zoom={13}
                      style={{ height: '400px', width: '100%' }}
                      id="complaint-location"
                    >
                      <TileLayer
                        attribution='&amp;copy <a href="http://osm.org/copyright">OpenStreetMap</a> contributors'
                        url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
                      />
                      <MapClickHandler onLocationSelect={handleLocationSelect} />
                      <MarkerComponent markerPosition={markerPosition} />
                    </MapContainer>
                    <div className="form-map-actions">
                      <Button
                        color="info"
                        className="btn-form-outline"
                        onClick={getUserLocation}
                        type="button"
                        disabled={!isNew && (isAdmin || isEmployee)}
                      >
                        <FontAwesomeIcon icon="map-marker-alt" />
                        &nbsp; Use my location
                      </Button>
                    </div>
                  </div>
                </section>

                <div className="form-actions">
                  <Button
                    tag={Link}
                    id="cancel-save"
                    data-cy="entityCreateCancelButton"
                    to="/complaint"
                    replace
                    color="info"
                    className="btn-form-outline"
                  >
                    <FontAwesomeIcon icon="arrow-left" />
                    <span>Back to complaints</span>
                  </Button>
                  <Button
                    color="primary"
                    id="save-entity"
                    data-cy="entityCreateSaveButton"
                    type="submit"
                    disabled={updating}
                    className="btn-form-primary"
                  >
                    <FontAwesomeIcon icon="save" />
                    <span>{isNew ? 'Create complaint' : 'Save changes'}</span>
                  </Button>
                </div>
              </div>
            </Form>
          </div>
        )}
      </div>
    </div>
  );
};

export default ComplaintUpdate;
