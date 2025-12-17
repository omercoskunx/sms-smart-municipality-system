import React, { useEffect, useState } from 'react';
import './complaint.scss';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { Button, Table, Card, CardHeader, CardBody, Row, Col, Input, FormGroup, Label, Form, InputGroup } from 'reactstrap';
import { JhiItemCount, JhiPagination, TextFormat, Translate, getPaginationState } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import { faSort, faSortDown, faSortUp, faFilter, faSearch } from '@fortawesome/free-solid-svg-icons';
import { APP_DATE_FORMAT } from 'app/config/constants';
import { ASC, DESC, ITEMS_PER_PAGE, SORT } from 'app/shared/util/pagination.constants';
import { overridePaginationStateWithQueryParams } from 'app/shared/util/entity-utils';
import { useAppDispatch, useAppSelector } from 'app/config/store';
import { reset } from './complaint.reducer';

import { getEntities, getMyComplaints, getAssignedComplaints } from './complaint.reducer';

export const Complaint = () => {
  const dispatch = useAppDispatch();

  const pageLocation = useLocation();
  const navigate = useNavigate();

  const [paginationState, setPaginationState] = useState(
    overridePaginationStateWithQueryParams(getPaginationState(pageLocation, ITEMS_PER_PAGE, 'id'), pageLocation.search),
  );

  const [filterOpen, setFilterOpen] = useState(false);
  const [searchTerm, setSearchTerm] = useState('');
  const [statusFilter, setStatusFilter] = useState('');
  const [priorityFilter, setPriorityFilter] = useState('');

  const complaintList = useAppSelector(state => state.complaint.entities);
  const loading = useAppSelector(state => state.complaint.loading);
  const totalItems = useAppSelector(state => state.complaint.totalItems);
  const isAuthenticated = useAppSelector(state => state.authentication.isAuthenticated);
  const isAdmin = useAppSelector(state => state.authentication.account.authorities?.includes('ROLE_ADMIN'));
  const account = useAppSelector(state => state.authentication.account);

  const getAllEntities = () => {
    console.warn('Fetching complaints with params:', {
      page: paginationState.activePage - 1,
      size: paginationState.itemsPerPage,
      sort: `${paginationState.sort},${paginationState.order}`,
    });

    // Read URL params for specialized filters
    const params = new URLSearchParams(pageLocation.search);
    const filterType = params.get('filter');

    // Fetch complaints assigned to the employee if requested
    if (filterType === 'assigned') {
      console.warn('Loading employee-assigned complaints...');
      dispatch(getAssignedComplaints());
    }
    // Non-admins see only their own complaints
    else if (!isAdmin) {
      dispatch(getMyComplaints());
    } else {
      dispatch(
        getEntities({
          page: paginationState.activePage - 1,
          size: paginationState.itemsPerPage,
          sort: `${paginationState.sort},${paginationState.order}`,
        }),
      );
    }
  };

  const sortEntities = () => {
    getAllEntities();
    const endURL = `?page=${paginationState.activePage}&sort=${paginationState.sort},${paginationState.order}`;
    if (pageLocation.search !== endURL) {
      navigate(`${pageLocation.pathname}${endURL}`);
    }
  };

  useEffect(() => {
    sortEntities();
  }, [paginationState.activePage, paginationState.order, paginationState.sort]);

  useEffect(() => {
    const params = new URLSearchParams(pageLocation.search);
    const page = params.get('page');
    const sort = params.get(SORT);
    if (page && sort) {
      const sortSplit = sort.split(',');
      setPaginationState({
        ...paginationState,
        activePage: +page,
        sort: sortSplit[0],
        order: sortSplit[1],
      });
    }
  }, [pageLocation.search]);

  // Trigger one more fetch once the page fully loads
  useEffect(() => {
    console.warn('Complaint component initialized - syncing list');
    handleSyncList();

    // Fetch complaints shortly after the view opens
    const timer = setTimeout(() => {
      getAllEntities();
    }, 500);

    return () => clearTimeout(timer);
  }, []);

  const sort = p => () => {
    setPaginationState({
      ...paginationState,
      order: paginationState.order === ASC ? DESC : ASC,
      sort: p,
    });
  };

  const handlePagination = currentPage =>
    setPaginationState({
      ...paginationState,
      activePage: currentPage,
    });

  const handleSyncList = () => {
    console.warn('Refreshing complaint list...');

    // Clear redux store items
    dispatch(reset());

    // Fetch again after a short delay
    setTimeout(() => {
      sortEntities();
    }, 100);
  };

  const toggleFilter = () => {
    setFilterOpen(!filterOpen);
  };

  const clearFilters = () => {
    setSearchTerm('');
    setStatusFilter('');
    setPriorityFilter('');
  };

  const getSortIconByFieldName = (fieldName: string) => {
    const sortFieldName = paginationState.sort;
    const order = paginationState.order;
    if (sortFieldName !== fieldName) {
      return faSort;
    }
    return order === ASC ? faSortUp : faSortDown;
  };

  const statusColors = {
    PENDING: 'warning',
    IN_PROGRESS: 'info',
    COMPLETED: 'success',
  };

  const priorityColors = {
    LOW: 'success',
    MEDIUM: 'info',
    HIGH: 'warning',
    URGENT: 'danger',
  };

  const statusLabels = {
    PENDING: 'Pending',
    IN_PROGRESS: 'In Progress',
    COMPLETED: 'Completed',
  };

  const priorityLabels = {
    LOW: 'Low',
    MEDIUM: 'Medium',
    HIGH: 'High',
    URGENT: 'Urgent',
  };

  // Apply search and filter inputs
  const filteredComplaints = complaintList
    ? complaintList.filter(complaint => {
        const matchesSearch = searchTerm
          ? complaint.title?.toLowerCase().includes(searchTerm.toLowerCase()) ||
            complaint.description?.toLowerCase().includes(searchTerm.toLowerCase())
          : true;

        const matchesStatus = statusFilter ? complaint.status === statusFilter : true;
        const matchesPriority = priorityFilter ? complaint.priority === priorityFilter : true;

        // URL parametrelerini kontrol et
        const params = new URLSearchParams(pageLocation.search);
        const filterType = params.get('filter');
        const statusParam = params.get('status');

        // Apply extra status filter from query params when present
        if (statusParam && complaint.status !== statusParam) {
          return false;
        }

        return matchesSearch && matchesStatus && matchesPriority;
      })
    : [];

  const totalFilteredComplaints = filteredComplaints.length;
  const summaryMetrics = filteredComplaints.reduce(
    (acc, complaint) => {
      if (complaint.status === 'COMPLETED') {
        acc.resolved += 1;
      }
      if (complaint.status === 'IN_PROGRESS') {
        acc.inProgress += 1;
      }
      if (complaint.priority === 'HIGH' || complaint.priority === 'URGENT') {
        acc.escalated += 1;
      }
      return acc;
    },
    { resolved: 0, inProgress: 0, escalated: 0 },
  );

  // Show link for employee-assigned complaints
  const isEmployee = account?.authorities?.includes('ROLE_EMPLOYEE');

  return (
    <div className="complaints-page">
      <Card className="complaints-shell shadow-sm">
        <CardHeader className="complaints-shell-header">
          <div className="header-content">
            <div>
              <p className="header-eyebrow">Service Desk</p>
              <h2 className="header-title">
                <FontAwesomeIcon icon="clipboard-list" className="me-2" />
                Complaints Workspace
              </h2>
              <p className="header-subtitle">
                Monitor every citizen request from intake to resolution with live filters, SMS summaries, and workforce routing.
              </p>
            </div>
            <div className="header-actions">
              <Button className="sms-btn-ghost me-2" color="link" onClick={handleSyncList} disabled={loading}>
                <FontAwesomeIcon icon="sync" spin={loading} className="me-2" />
                Refresh
              </Button>
              {isAuthenticated && isEmployee && (
                <Link to="/employee-panel" className="btn sms-btn-outline me-2" data-cy="employeePanelButton">
                  <FontAwesomeIcon icon="tachometer-alt" className="me-2" />
                  Employee Panel
                </Link>
              )}
              {isAuthenticated && !isEmployee && !isAdmin && (
                <Link to="/complaint/new" className="btn sms-btn-primary" id="jh-create-entity" data-cy="entityCreateButton">
                  <FontAwesomeIcon icon="plus" className="me-2" />
                  New Complaint
                </Link>
              )}
            </div>
          </div>
        </CardHeader>

        <CardBody className="complaints-shell-body">
          <Row className="complaints-stats gy-3 gx-3">
            <Col md="4">
              <div className="stat-card total">
                <p>Total Complaints</p>
                <h3>{totalFilteredComplaints}</h3>
                <span>Current view</span>
              </div>
            </Col>
            <Col md="4">
              <div className="stat-card resolved">
                <p>Resolved</p>
                <h3>{summaryMetrics.resolved}</h3>
                <span>Closed in the selected window</span>
              </div>
            </Col>
            <Col md="4">
              <div className="stat-card escalated">
                <p>Escalated</p>
                <h3>{summaryMetrics.escalated}</h3>
                <span>High or urgent priority</span>
              </div>
            </Col>
          </Row>

          <div className="complaints-toolbar d-flex flex-column flex-lg-row align-items-lg-center justify-content-between">
            <div className="toolbar-filters mb-3 mb-lg-0">
              <Button color="link" className="sms-btn-ghost me-2" onClick={toggleFilter}>
                <FontAwesomeIcon icon={faFilter} className="me-2" />
                Filters
              </Button>
              {filterOpen && (
                <Button color="link" className="sms-btn-outline" onClick={clearFilters}>
                  Clear Filters
                </Button>
              )}
            </div>
            <div className="complaints-search">
              <InputGroup>
                <Input type="text" placeholder="Search complaints..." value={searchTerm} onChange={e => setSearchTerm(e.target.value)} />
                <Button color="link" className="sms-btn-primary">
                  <FontAwesomeIcon icon={faSearch} />
                </Button>
              </InputGroup>
            </div>
          </div>

          {filterOpen && (
            <Card className="filter-panel mb-4">
              <CardBody>
                <Form>
                  <Row>
                    <Col md={6}>
                      <FormGroup>
                        <Label for="statusFilter">Status</Label>
                        <Input
                          type="select"
                          name="statusFilter"
                          id="statusFilter"
                          value={statusFilter}
                          onChange={e => setStatusFilter(e.target.value)}
                        >
                          <option value="">All</option>
                          <option value="PENDING">Pending</option>
                          <option value="IN_PROGRESS">In Progress</option>
                          <option value="COMPLETED">Completed</option>
                        </Input>
                      </FormGroup>
                    </Col>
                    <Col md={6}>
                      <FormGroup>
                        <Label for="priorityFilter">Priority</Label>
                        <Input
                          type="select"
                          name="priorityFilter"
                          id="priorityFilter"
                          value={priorityFilter}
                          onChange={e => setPriorityFilter(e.target.value)}
                        >
                          <option value="">All</option>
                          <option value="LOW">Low</option>
                          <option value="MEDIUM">Medium</option>
                          <option value="HIGH">High</option>
                          <option value="URGENT">Urgent</option>
                        </Input>
                      </FormGroup>
                    </Col>
                  </Row>
                </Form>
              </CardBody>
            </Card>
          )}

          {filteredComplaints && filteredComplaints.length > 0 ? (
            <Table responsive hover className="complaints-table align-middle">
              <thead>
                <tr>
                  <th className="hand" onClick={sort('id')}>
                    No <FontAwesomeIcon icon={getSortIconByFieldName('id')} />
                  </th>
                  <th className="hand" onClick={sort('title')}>
                    Title <FontAwesomeIcon icon={getSortIconByFieldName('title')} />
                  </th>
                  <th id="category-header">
                    <div className="d-flex">
                      <span onClick={sort('category.name')}>
                        <Translate contentKey="smsApp.complaint.category">Category</Translate>
                      </span>
                      <FontAwesomeIcon icon={getSortIconByFieldName('category.name')} />
                    </div>
                  </th>
                  <th className="hand" onClick={sort('status')}>
                    Status <FontAwesomeIcon icon={getSortIconByFieldName('status')} />
                  </th>
                  <th className="hand" onClick={sort('priority')}>
                    Priority <FontAwesomeIcon icon={getSortIconByFieldName('priority')} />
                  </th>
                  <th id="region-header">
                    <div className="d-flex">
                      <span onClick={sort('region.name')}>
                        <Translate contentKey="smsApp.complaint.region">Region</Translate>
                      </span>
                      <FontAwesomeIcon icon={getSortIconByFieldName('region.name')} />
                    </div>
                  </th>
                  <th className="hand" onClick={sort('createdDate')}>
                    Date <FontAwesomeIcon icon={getSortIconByFieldName('createdDate')} />
                  </th>
                  <th id="assignedEmployee-header">
                    <div className="d-flex">
                      <span onClick={sort('assignedEmployee.lastName')}>
                        <Translate contentKey="smsApp.complaint.assignedEmployee">Assigned Employee</Translate>
                      </span>
                      <FontAwesomeIcon icon={getSortIconByFieldName('assignedEmployee.lastName')} />
                    </div>
                  </th>
                  <th className="text-end">Actions</th>
                </tr>
              </thead>
              <tbody>
                {filteredComplaints.map((complaint, i) => (
                  <tr key={`entity-${i}`} data-cy="entityTable">
                    <td>
                      <Link to={`/complaint/${complaint.id}`} className="fw-bold">
                        #{complaint.id}
                      </Link>
                    </td>
                    <td>
                      <Link to={`/complaint/${complaint.id}`} className="complaint-title-link">
                        {complaint.title}
                      </Link>
                    </td>
                    <td>
                      {complaint.category && complaint.category.id ? (
                        <Link to={`/category/${complaint.category.id}`}>
                          {complaint.category.name || <span className="chip chip-warning">Unnamed</span>}
                        </Link>
                      ) : (
                        <span className="chip chip-warning">Unassigned</span>
                      )}
                    </td>
                    <td>
                      <span className={`status-chip status-${(complaint.status || '').toLowerCase()}`}>
                        {statusLabels[complaint.status] || complaint.status}
                      </span>
                    </td>
                    <td>
                      <span className={`priority-chip priority-${(complaint.priority || '').toLowerCase()}`}>
                        {priorityLabels[complaint.priority] || complaint.priority}
                      </span>
                    </td>
                    <td>
                      {complaint.region && complaint.region.id ? (
                        <Link to={`/region/${complaint.region.id}`}>
                          {complaint.region.name || <span className="chip chip-warning">Unnamed</span>}
                        </Link>
                      ) : (
                        <span className="chip chip-warning">Unassigned</span>
                      )}
                    </td>
                    <td>
                      {complaint.createdDate ? <TextFormat type="date" value={complaint.createdDate} format={APP_DATE_FORMAT} /> : '-'}
                    </td>
                    <td>
                      {complaint.assignedEmployee && complaint.assignedEmployee.id ? (
                        <Link to={`/employee/${complaint.assignedEmployee.id}`}>
                          {(complaint.assignedEmployee.firstName || '') + ' ' + (complaint.assignedEmployee.lastName || '')}
                        </Link>
                      ) : (
                        <span className="chip chip-warning">Unassigned</span>
                      )}
                    </td>
                    <td className="text-end">
                      <div className="sms-action-buttons">
                        <Link to={`/complaint/${complaint.id}`} className="sms-action-btn neutral" data-cy="entityDetailsButton">
                          <FontAwesomeIcon icon="eye" />
                          <span>View</span>
                        </Link>
                        {(isAdmin || (account && complaint.user && account.login === complaint.user.login)) && (
                          <Link
                            to={`/complaint/${complaint.id}/edit?page=${paginationState.activePage}&sort=${paginationState.sort},${paginationState.order}`}
                            className="sms-action-btn primary"
                            data-cy="entityEditButton"
                          >
                            <FontAwesomeIcon icon="pencil-alt" />
                            <span>Edit</span>
                          </Link>
                        )}
                        {isAdmin && (
                          <Link
                            to={`/complaint/${complaint.id}/delete?page=${paginationState.activePage}&sort=${paginationState.sort},${paginationState.order}`}
                            className="sms-action-btn danger"
                            data-cy="entityDeleteButton"
                          >
                            <FontAwesomeIcon icon="trash" />
                            <span>Delete</span>
                          </Link>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </Table>
          ) : (
            !loading && (
              <div className="complaints-empty">
                <FontAwesomeIcon icon="exclamation-triangle" className="me-2" />
                <span>No complaints match your search criteria.</span>
              </div>
            )
          )}
        </CardBody>
      </Card>
      {totalItems ? (
        <div className={complaintList && complaintList.length > 0 ? 'complaints-pagination' : 'd-none'}>
          <Row className="justify-content-center">
            <JhiItemCount page={paginationState.activePage} total={totalItems} itemsPerPage={paginationState.itemsPerPage} i18nEnabled />
          </Row>
          <Row className="justify-content-center">
            <JhiPagination
              activePage={paginationState.activePage}
              onSelect={handlePagination}
              maxButtons={5}
              itemsPerPage={paginationState.itemsPerPage}
              totalItems={totalItems}
            />
          </Row>
        </div>
      ) : (
        ''
      )}
    </div>
  );
};

export default Complaint;
