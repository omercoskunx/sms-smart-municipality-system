import React, { useEffect } from 'react';
import { Link, useParams } from 'react-router-dom';
import { Button, Col, Row } from 'reactstrap';
import { TextFormat, Translate } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';

import { APP_DATE_FORMAT } from 'app/config/constants';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntity } from './complaint-log.reducer';

export const ComplaintLogDetail = () => {
  const dispatch = useAppDispatch();

  const { id } = useParams<'id'>();

  useEffect(() => {
    dispatch(getEntity(id));
  }, []);

  const complaintLogEntity = useAppSelector(state => state.complaintLog.entity);
  return (
    <Row>
      <Col md="8">
        <h2 data-cy="complaintLogDetailsHeading">
          <Translate contentKey="smsApp.complaintLog.detail.title">ComplaintLog</Translate>
        </h2>
        <dl className="jh-entity-details">
          <dt>
            <span id="id">
              <Translate contentKey="global.field.id">ID</Translate>
            </span>
          </dt>
          <dd>{complaintLogEntity.id}</dd>
          <dt>
            <span id="oldStatus">
              <Translate contentKey="smsApp.complaintLog.oldStatus">Old Status</Translate>
            </span>
          </dt>
          <dd>{complaintLogEntity.oldStatus}</dd>
          <dt>
            <span id="newStatus">
              <Translate contentKey="smsApp.complaintLog.newStatus">New Status</Translate>
            </span>
          </dt>
          <dd>{complaintLogEntity.newStatus}</dd>
          <dt>
            <span id="oldAssignedEmployee">
              <Translate contentKey="smsApp.complaintLog.oldAssignedEmployee">Old Assigned Employee</Translate>
            </span>
          </dt>
          <dd>{complaintLogEntity.oldAssignedEmployee}</dd>
          <dt>
            <span id="newAssignedEmployee">
              <Translate contentKey="smsApp.complaintLog.newAssignedEmployee">New Assigned Employee</Translate>
            </span>
          </dt>
          <dd>{complaintLogEntity.newAssignedEmployee}</dd>
          <dt>
            <span id="comment">
              <Translate contentKey="smsApp.complaintLog.comment">Comment</Translate>
            </span>
          </dt>
          <dd>{complaintLogEntity.comment}</dd>
          <dt>
            <span id="changeDate">
              <Translate contentKey="smsApp.complaintLog.changeDate">Change Date</Translate>
            </span>
          </dt>
          <dd>
            {complaintLogEntity.changeDate ? (
              <TextFormat value={complaintLogEntity.changeDate} type="date" format={APP_DATE_FORMAT} />
            ) : null}
          </dd>
          <dt>
            <span id="changedBy">
              <Translate contentKey="smsApp.complaintLog.changedBy">Changed By</Translate>
            </span>
          </dt>
          <dd>{complaintLogEntity.changedBy}</dd>
        </dl>
        <Button tag={Link} to="/complaint-log" replace color="info" data-cy="entityDetailsBackButton">
          <FontAwesomeIcon icon="arrow-left" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.back">Back</Translate>
          </span>
        </Button>
        &nbsp;
        <Button tag={Link} to={`/complaint-log/${complaintLogEntity.id}/edit`} replace color="primary">
          <FontAwesomeIcon icon="pencil-alt" />{' '}
          <span className="d-none d-md-inline">
            <Translate contentKey="entity.action.edit">Edit</Translate>
          </span>
        </Button>
      </Col>
    </Row>
  );
};

export default ComplaintLogDetail;
