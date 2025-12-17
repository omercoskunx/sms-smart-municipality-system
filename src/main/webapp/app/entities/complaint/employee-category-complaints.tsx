import 'app/modules/employee-panel/employee-panel.scss';

import React, { useEffect, useState } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { Button, Table, Badge, Card, CardHeader, CardBody, Row, Col, Input, FormGroup, Label, Form, InputGroup } from 'reactstrap';
import { JhiItemCount, JhiPagination, TextFormat, Translate, getPaginationState } from 'react-jhipster';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import { faSort, faSortDown, faSortUp, faFilter, faSearch } from '@fortawesome/free-solid-svg-icons';
import { APP_DATE_FORMAT } from 'app/config/constants';
import { ASC, DESC, ITEMS_PER_PAGE, SORT } from 'app/shared/util/pagination.constants';
import { overridePaginationStateWithQueryParams } from 'app/shared/util/entity-utils';
import { useAppDispatch, useAppSelector } from 'app/config/store';
import { reset } from './complaint.reducer';

import { getEntities } from './complaint.reducer';
import { getEntities as getCategories } from '../category/category.reducer';

export const EmployeeCategoryComplaints = () => {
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
  const [selectedCategory, setSelectedCategory] = useState('');

  const complaintList = useAppSelector(state => state.complaint.entities);
  const loading = useAppSelector(state => state.complaint.loading);
  const totalItems = useAppSelector(state => state.complaint.totalItems);
  const categoryList = useAppSelector(state => state.category.entities);
  const isAuthenticated = useAppSelector(state => state.authentication.isAuthenticated);
  const isAdmin = useAppSelector(state => state.authentication.account.authorities?.includes('ROLE_ADMIN'));
  const account = useAppSelector(state => state.authentication.account);

  // Fetch complaints for the selected category filters
  const getAllEntities = () => {
    dispatch(
      getEntities({
        page: paginationState.activePage - 1,
        size: paginationState.itemsPerPage,
        sort: `${paginationState.sort},${paginationState.order}`,
      }),
    );
  };

  // Load category list for dropdowns
  const loadCategories = () => {
    dispatch(getCategories({}));
  };

  const handlePagination = currentPage =>
    setPaginationState({
      ...paginationState,
      activePage: currentPage,
    });

  useEffect(() => {
    loadCategories();
    getAllEntities();
  }, []);

  // Reload complaints on pagination or sort change
  useEffect(() => {
    getAllEntities();
  }, [paginationState.activePage, paginationState.order, paginationState.sort]);

  const handleSyncList = () => {
    dispatch(reset());
    setTimeout(() => {
      getAllEntities();
    }, 100);
  };

  const toggleFilter = () => {
    setFilterOpen(!filterOpen);
  };

  const clearFilters = () => {
    setSearchTerm('');
    setStatusFilter('');
    setPriorityFilter('');
    setSelectedCategory('');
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

  // Apply filters on top of pagination payload
  const filteredComplaints = complaintList
    ? complaintList.filter(complaint => {
        const matchesSearch = searchTerm
          ? complaint.title?.toLowerCase().includes(searchTerm.toLowerCase()) ||
            complaint.description?.toLowerCase().includes(searchTerm.toLowerCase())
          : true;

        const matchesStatus = statusFilter ? complaint.status === statusFilter : true;
        const matchesPriority = priorityFilter ? complaint.priority === priorityFilter : true;
        const matchesCategory = selectedCategory
          ? complaint.category && complaint.category.id && complaint.category.id.toString() === selectedCategory
          : true;

        return matchesSearch && matchesStatus && matchesPriority && matchesCategory;
      })
    : [];

  return (
    <div>
      <Card className="shadow mb-4">
        <CardHeader className="bg-primary text-white">
          <div className="d-flex justify-content-between align-items-center">
            <h2 className="mb-0">
              <FontAwesomeIcon icon="list" className="me-2" />
              Category Complaints
            </h2>
            <div>
              <Button className="me-2" color="light" onClick={handleSyncList} disabled={loading}>
                <FontAwesomeIcon icon="sync" spin={loading} /> Refresh
              </Button>
            </div>
          </div>
        </CardHeader>

        <CardBody className="pt-0">
          <div className="d-flex justify-content-between align-items-center py-3">
            <div>
              <Button color="secondary" onClick={toggleFilter} className="me-2">
                <FontAwesomeIcon icon={faFilter} /> Filter
              </Button>
              {filterOpen && (
                <Button color="light" onClick={clearFilters} size="sm">
                  Clear filters
                </Button>
              )}
            </div>
            <div className="d-flex align-items-center">
              <InputGroup>
                <Input type="text" placeholder="Search complaints..." value={searchTerm} onChange={e => setSearchTerm(e.target.value)} />
                <Button color="secondary">
                  <FontAwesomeIcon icon={faSearch} />
                </Button>
              </InputGroup>
            </div>
          </div>

          {filterOpen && (
            <Card className="mb-3 border">
              <CardBody className="bg-light">
                <Form>
                  <Row>
                    <Col md={4}>
                      <FormGroup>
                        <Label for="categoryFilter">Category</Label>
                        <Input
                          type="select"
                          name="categoryFilter"
                          id="categoryFilter"
                          value={selectedCategory}
                          onChange={e => setSelectedCategory(e.target.value)}
                        >
                          <option value="">All categories</option>
                          {categoryList &&
                            categoryList.map(category => (
                              <option key={category.id} value={category.id.toString()}>
                                {category.name}
                              </option>
                            ))}
                        </Input>
                      </FormGroup>
                    </Col>
                    <Col md={4}>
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
                          <option value="IN_PROGRESS">In progress</option>
                          <option value="COMPLETED">Completed</option>
                        </Input>
                      </FormGroup>
                    </Col>
                    <Col md={4}>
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
            <Table responsive striped hover className="mb-0 align-middle">
              <thead>
                <tr>
                  <th>No</th>
                  <th>Title</th>
                  <th>Category</th>
                  <th>Status</th>
                  <th>Priority</th>
                  <th>Region</th>
                  <th>Date</th>
                  <th className="text-end">Actions</th>
                </tr>
              </thead>
              <tbody>
                {filteredComplaints.map((complaint, i) => (
                  <tr key={`entity-${i}`} data-cy="entityTable">
                    <td>
                      <Link to={`/complaint/${complaint.id}`} className="text-primary fw-bold">
                        #{complaint.id}
                      </Link>
                    </td>
                    <td>
                      <Link to={`/complaint/${complaint.id}`} className="text-primary">
                        {complaint.title}
                      </Link>
                    </td>
                    <td>
                      {complaint.category && complaint.category.id ? (
                        <Link to={`/category/${complaint.category.id}`}>
                          {complaint.category.name || <Badge color="warning">Name missing</Badge>}
                        </Link>
                      ) : (
                        <Badge color="warning">Unassigned</Badge>
                      )}
                    </td>
                    <td>
                      <Badge color={statusColors[complaint.status]} pill>
                        {statusLabels[complaint.status]}
                      </Badge>
                    </td>
                    <td>
                      <Badge color={priorityColors[complaint.priority]} pill>
                        {priorityLabels[complaint.priority]}
                      </Badge>
                    </td>
                    <td>
                      {complaint.region && complaint.region.id ? (
                        <Link to={`/region/${complaint.region.id}`}>
                          {complaint.region.name || <Badge color="warning">Name missing</Badge>}
                        </Link>
                      ) : (
                        <Badge color="warning">Unassigned</Badge>
                      )}
                    </td>
                    <td>
                      {complaint.createdDate ? <TextFormat type="date" value={complaint.createdDate} format={APP_DATE_FORMAT} /> : null}
                    </td>
                    <td className="text-end">
                      <div className="btn-group flex-btn-group-container">
                        <Button tag={Link} to={`/complaint/${complaint.id}`} color="info" size="sm" data-cy="entityDetailsButton">
                          <FontAwesomeIcon icon="eye" />
                          <span className="d-none d-md-inline ms-1">View</span>
                        </Button>
                        <Button tag={Link} to={`/complaint/${complaint.id}/edit`} color="primary" size="sm" data-cy="entityEditButton">
                          <FontAwesomeIcon icon="pencil-alt" />
                          <span className="d-none d-md-inline ms-1">Edit</span>
                        </Button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </Table>
          ) : (
            !loading && (
              <div className="alert alert-warning m-3">
                <FontAwesomeIcon icon="exclamation-triangle" className="me-2" />
                <span>No complaints match the selected filters.</span>
              </div>
            )
          )}
        </CardBody>
      </Card>
      {totalItems ? (
        <div className={complaintList && complaintList.length > 0 ? 'px-4 bg-white border rounded-bottom pt-3' : 'd-none'}>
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

export default EmployeeCategoryComplaints;
