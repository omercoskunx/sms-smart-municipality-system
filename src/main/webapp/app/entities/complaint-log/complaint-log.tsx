import React, { useEffect, useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { Button, Table } from 'reactstrap';
import { TextFormat, Translate, getSortState } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import { faSort, faSortDown, faSortUp } from '@fortawesome/free-solid-svg-icons';
import { APP_DATE_FORMAT } from 'app/config/constants';
import { ASC, DESC } from 'app/shared/util/pagination.constants';
import { overrideSortStateWithQueryParams } from 'app/shared/util/entity-utils';
import { useAppDispatch, useAppSelector } from 'app/config/store';

import { getEntities } from './complaint-log.reducer';

export const ComplaintLog = () => {
  const dispatch = useAppDispatch();

  const pageLocation = useLocation();
  const navigate = useNavigate();

  const [sortState, setSortState] = useState(overrideSortStateWithQueryParams(getSortState(pageLocation, 'id'), pageLocation.search));

  const complaintLogList = useAppSelector(state => state.complaintLog.entities);
  const loading = useAppSelector(state => state.complaintLog.loading);

  const getAllEntities = () => {
    dispatch(
      getEntities({
        sort: `${sortState.sort},${sortState.order}`,
      }),
    );
  };

  const sortEntities = () => {
    getAllEntities();
    const endURL = `?sort=${sortState.sort},${sortState.order}`;
    if (pageLocation.search !== endURL) {
      navigate(`${pageLocation.pathname}${endURL}`);
    }
  };

  useEffect(() => {
    sortEntities();
  }, [sortState.order, sortState.sort]);

  const sort = p => () => {
    setSortState({
      ...sortState,
      order: sortState.order === ASC ? DESC : ASC,
      sort: p,
    });
  };

  const handleSyncList = () => {
    sortEntities();
  };

  const getSortIconByFieldName = (fieldName: string) => {
    const sortFieldName = sortState.sort;
    const order = sortState.order;
    if (sortFieldName !== fieldName) {
      return faSort;
    }
    return order === ASC ? faSortUp : faSortDown;
  };

  return (
    <div>
      <h2 id="complaint-log-heading" data-cy="ComplaintLogHeading">
        <Translate contentKey="smsApp.complaintLog.home.title">Complaint Logs</Translate>
        <div className="d-flex justify-content-end">
          <Button className="me-2" color="info" onClick={handleSyncList} disabled={loading}>
            <FontAwesomeIcon icon="sync" spin={loading} />{' '}
            <Translate contentKey="smsApp.complaintLog.home.refreshListLabel">Refresh List</Translate>
          </Button>
          <Link to="/complaint-log/new" className="btn btn-primary jh-create-entity" id="jh-create-entity" data-cy="entityCreateButton">
            <FontAwesomeIcon icon="plus" />
            &nbsp;
            <Translate contentKey="smsApp.complaintLog.home.createLabel">Create new Complaint Log</Translate>
          </Link>
        </div>
      </h2>
      <div className="table-responsive">
        {complaintLogList && complaintLogList.length > 0 ? (
          <Table responsive>
            <thead>
              <tr>
                <th className="hand" onClick={sort('id')}>
                  <Translate contentKey="smsApp.complaintLog.id">ID</Translate> <FontAwesomeIcon icon={getSortIconByFieldName('id')} />
                </th>
                <th className="hand" onClick={sort('oldStatus')}>
                  <Translate contentKey="smsApp.complaintLog.oldStatus">Old Status</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('oldStatus')} />
                </th>
                <th className="hand" onClick={sort('newStatus')}>
                  <Translate contentKey="smsApp.complaintLog.newStatus">New Status</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('newStatus')} />
                </th>
                <th className="hand" onClick={sort('oldAssignedEmployee')}>
                  <Translate contentKey="smsApp.complaintLog.oldAssignedEmployee">Old Assigned Employee</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('oldAssignedEmployee')} />
                </th>
                <th className="hand" onClick={sort('newAssignedEmployee')}>
                  <Translate contentKey="smsApp.complaintLog.newAssignedEmployee">New Assigned Employee</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('newAssignedEmployee')} />
                </th>
                <th className="hand" onClick={sort('comment')}>
                  <Translate contentKey="smsApp.complaintLog.comment">Comment</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('comment')} />
                </th>
                <th className="hand" onClick={sort('changeDate')}>
                  <Translate contentKey="smsApp.complaintLog.changeDate">Change Date</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('changeDate')} />
                </th>
                <th className="hand" onClick={sort('changedBy')}>
                  <Translate contentKey="smsApp.complaintLog.changedBy">Changed By</Translate>{' '}
                  <FontAwesomeIcon icon={getSortIconByFieldName('changedBy')} />
                </th>
                <th />
              </tr>
            </thead>
            <tbody>
              {complaintLogList.map((complaintLog, i) => (
                <tr key={`entity-${i}`} data-cy="entityTable">
                  <td>
                    <Button tag={Link} to={`/complaint-log/${complaintLog.id}`} color="link" size="sm">
                      {complaintLog.id}
                    </Button>
                  </td>
                  <td>
                    <Translate contentKey={`smsApp.Status.${complaintLog.oldStatus}`} />
                  </td>
                  <td>
                    <Translate contentKey={`smsApp.Status.${complaintLog.newStatus}`} />
                  </td>
                  <td>{complaintLog.oldAssignedEmployee}</td>
                  <td>{complaintLog.newAssignedEmployee}</td>
                  <td>{complaintLog.comment}</td>
                  <td>
                    {complaintLog.changeDate ? <TextFormat type="date" value={complaintLog.changeDate} format={APP_DATE_FORMAT} /> : null}
                  </td>
                  <td>{complaintLog.changedBy}</td>
                  <td className="text-end">
                    <div className="btn-group flex-btn-group-container">
                      <Button tag={Link} to={`/complaint-log/${complaintLog.id}`} color="info" size="sm" data-cy="entityDetailsButton">
                        <FontAwesomeIcon icon="eye" />{' '}
                        <span className="d-none d-md-inline">
                          <Translate contentKey="entity.action.view">View</Translate>
                        </span>
                      </Button>
                      <Button tag={Link} to={`/complaint-log/${complaintLog.id}/edit`} color="primary" size="sm" data-cy="entityEditButton">
                        <FontAwesomeIcon icon="pencil-alt" />{' '}
                        <span className="d-none d-md-inline">
                          <Translate contentKey="entity.action.edit">Edit</Translate>
                        </span>
                      </Button>
                      <Button
                        onClick={() => (window.location.href = `/complaint-log/${complaintLog.id}/delete`)}
                        color="danger"
                        size="sm"
                        data-cy="entityDeleteButton"
                      >
                        <FontAwesomeIcon icon="trash" />{' '}
                        <span className="d-none d-md-inline">
                          <Translate contentKey="entity.action.delete">Delete</Translate>
                        </span>
                      </Button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </Table>
        ) : (
          !loading && (
            <div className="alert alert-warning">
              <Translate contentKey="smsApp.complaintLog.home.notFound">No Complaint Logs found</Translate>
            </div>
          )
        )}
      </div>
    </div>
  );
};

export default ComplaintLog;
