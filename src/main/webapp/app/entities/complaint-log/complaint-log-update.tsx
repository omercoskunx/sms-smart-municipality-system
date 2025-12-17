import React, { useEffect } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { Translate, ValidatedField, ValidatedForm, translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { convertDateTimeFromServer, convertDateTimeToServer, displayDefaultDateTime } from 'app/shared/util/date-utils';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { Status } from 'app/shared/model/enumerations/status.model';
import { createEntity, getEntity, reset, updateEntity } from './complaint-log.reducer';

export const ComplaintLogUpdate = () => {
  const dispatch = useAppDispatch();

  const navigate = useNavigate();

  const { id } = useParams<'id'>();
  const isNew = id === undefined;

  const complaintLogEntity = useAppSelector(state => state.complaintLog.entity);
  const loading = useAppSelector(state => state.complaintLog.loading);
  const updating = useAppSelector(state => state.complaintLog.updating);
  const updateSuccess = useAppSelector(state => state.complaintLog.updateSuccess);
  const statusValues = Object.keys(Status);

  const handleClose = () => {
    navigate('/complaint-log');
  };

  useEffect(() => {
    if (isNew) {
      dispatch(reset());
    } else {
      dispatch(getEntity(id));
    }
  }, []);

  useEffect(() => {
    if (updateSuccess) {
      handleClose();
    }
  }, [updateSuccess]);

  const saveEntity = values => {
    if (values.id !== undefined && typeof values.id !== 'number') {
      values.id = Number(values.id);
    }
    values.changeDate = convertDateTimeToServer(values.changeDate);

    const entity = {
      ...complaintLogEntity,
      ...values,
    };

    if (isNew) {
      dispatch(createEntity(entity));
    } else {
      dispatch(updateEntity(entity));
    }
  };

  const defaultValues = () =>
    isNew
      ? {
          changeDate: displayDefaultDateTime(),
        }
      : {
          oldStatus: 'PENDING',
          newStatus: 'PENDING',
          ...complaintLogEntity,
          changeDate: convertDateTimeFromServer(complaintLogEntity.changeDate),
        };

  return (
    <div>
      <Row className="justify-content-center">
        <Col md="8">
          <h2 id="smsApp.complaintLog.home.createOrEditLabel" data-cy="ComplaintLogCreateUpdateHeading">
            <Translate contentKey="smsApp.complaintLog.home.createOrEditLabel">Create or edit a ComplaintLog</Translate>
          </h2>
        </Col>
      </Row>
      <Row className="justify-content-center">
        <Col md="8">
          {loading ? (
            <p>Loading...</p>
          ) : (
            <ValidatedForm defaultValues={defaultValues()} onSubmit={saveEntity}>
              {!isNew ? (
                <ValidatedField
                  name="id"
                  required
                  readOnly
                  id="complaint-log-id"
                  label={translate('global.field.id')}
                  validate={{ required: true }}
                />
              ) : null}
              <ValidatedField
                label={translate('smsApp.complaintLog.oldStatus')}
                id="complaint-log-oldStatus"
                name="oldStatus"
                data-cy="oldStatus"
                type="select"
              >
                {statusValues.map(status => (
                  <option value={status} key={status}>
                    {translate(`smsApp.Status.${status}`)}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField
                label={translate('smsApp.complaintLog.newStatus')}
                id="complaint-log-newStatus"
                name="newStatus"
                data-cy="newStatus"
                type="select"
              >
                {statusValues.map(status => (
                  <option value={status} key={status}>
                    {translate(`smsApp.Status.${status}`)}
                  </option>
                ))}
              </ValidatedField>
              <ValidatedField
                label={translate('smsApp.complaintLog.oldAssignedEmployee')}
                id="complaint-log-oldAssignedEmployee"
                name="oldAssignedEmployee"
                data-cy="oldAssignedEmployee"
                type="text"
              />
              <ValidatedField
                label={translate('smsApp.complaintLog.newAssignedEmployee')}
                id="complaint-log-newAssignedEmployee"
                name="newAssignedEmployee"
                data-cy="newAssignedEmployee"
                type="text"
              />
              <ValidatedField
                label={translate('smsApp.complaintLog.comment')}
                id="complaint-log-comment"
                name="comment"
                data-cy="comment"
                type="text"
              />
              <ValidatedField
                label={translate('smsApp.complaintLog.changeDate')}
                id="complaint-log-changeDate"
                name="changeDate"
                data-cy="changeDate"
                type="datetime-local"
                placeholder="YYYY-MM-DD HH:mm"
              />
              <ValidatedField
                label={translate('smsApp.complaintLog.changedBy')}
                id="complaint-log-changedBy"
                name="changedBy"
                data-cy="changedBy"
                type="text"
                validate={{
                  required: { value: true, message: translate('entity.validation.required') },
                }}
              />
              <Button tag={Link} id="cancel-save" data-cy="entityCreateCancelButton" to="/complaint-log" replace color="info">
                <FontAwesomeIcon icon="arrow-left" />
                &nbsp;
                <span className="d-none d-md-inline">
                  <Translate contentKey="entity.action.back">Back</Translate>
                </span>
              </Button>
              &nbsp;
              <Button color="primary" id="save-entity" data-cy="entityCreateSaveButton" type="submit" disabled={updating}>
                <FontAwesomeIcon icon="save" />
                &nbsp;
                <Translate contentKey="entity.action.save">Save</Translate>
              </Button>
            </ValidatedForm>
          )}
        </Col>
      </Row>
    </div>
  );
};

export default ComplaintLogUpdate;
