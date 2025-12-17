import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import {
  Row,
  Col,
  Card,
  CardHeader,
  CardBody,
  Progress,
  Button,
  Table,
  Spinner,
  ListGroup,
  ListGroupItem,
  Collapse,
  Modal,
  ModalHeader,
  ModalBody,
  ModalFooter,
} from 'reactstrap';
import { useAppSelector, useAppDispatch } from 'app/config/store';
import axios from 'axios';

import { Bar, Doughnut, Line } from 'react-chartjs-2';
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  BarElement,
  Title,
  Tooltip,
  Legend,
  ArcElement,
  PointElement,
  LineElement,
} from 'chart.js';

// Redux ve data gereksinimleri
import { getEntities as getComplaints } from 'app/entities/complaint/complaint.reducer';
import { getEntities as getCategories } from 'app/entities/category/category.reducer';
import { analyzeDashboard } from 'app/shared/services/openai.service';
import dayjs from 'dayjs';
import { getEntities as getEmployees } from 'app/entities/employee/employee.reducer';

// Register ChartJS components
ChartJS.register(CategoryScale, LinearScale, BarElement, Title, Tooltip, Legend, ArcElement, PointElement, LineElement);

const Dashboard = () => {
  const dispatch = useAppDispatch();

  // Kullanıcı bilgilerini al
  const account = useAppSelector(state => state.authentication.account);

  // Şikayet ve kategori verilerini Redux store'dan al
  const complaints = useAppSelector(state => state.complaint.entities);
  const categories = useAppSelector(state => state.category.entities);
  const loadingComplaints = useAppSelector(state => state.complaint.loading);
  const loadingCategories = useAppSelector(state => state.category.loading);

  // OpenAI Dashboard analizi
  const openAIDashboard = useAppSelector(state => state.openai.dashboardEntity);
  const openAILoading = useAppSelector(state => state.openai.loading);

  // Açılır kapanır paneller için state
  const [isTopIssuesOpen, setIsTopIssuesOpen] = useState<boolean>(true);
  const [isBudgetOpen, setIsBudgetOpen] = useState<boolean>(true);
  const [isImprovementOpen, setIsImprovementOpen] = useState<boolean>(true);

  // Memnuniyet oranı state'i
  const [satisfactionRate, setSatisfactionRate] = useState<number>(0);
  const [loadingSatisfaction, setLoadingSatisfaction] = useState<boolean>(false);

  // Yeni eklenen state
  const [employeeAnalysisModalOpen, setEmployeeAnalysisModalOpen] = useState(false);
  const toggleEmployeeAnalysisModal = () => setEmployeeAnalysisModalOpen(!employeeAnalysisModalOpen);

  // Yeni eklenen state
  const employees = useAppSelector(state => state.employee.entities);
  const employeesLoading = useAppSelector(state => state.employee.loading);
  const complaintsLoading = useAppSelector(state => state.complaint.loading);

  // Yeni state'ler:
  const [employeeAIAnalysis, setEmployeeAIAnalysis] = useState(null);
  const [employeeAIAnalysisLoading, setEmployeeAIAnalysisLoading] = useState(false);
  const [employeeAIAnalysisError, setEmployeeAIAnalysisError] = useState(null);

  // Çalışan performans istatistiklerini hesapla
  const employeeStats = employees.map(emp => {
    const empComplaints = complaints.filter(c => c.assignedEmployee && c.assignedEmployee.id === emp.id && c.status === 'COMPLETED');
    let totalDays = 0;
    empComplaints.forEach(c => {
      if (c.createdDate && c.lastModifiedDate) {
        const created = new Date(c.createdDate);
        const resolved = new Date(c.lastModifiedDate);
        const diffDays = (resolved.getTime() - created.getTime()) / (1000 * 60 * 60 * 24);
        totalDays += diffDays;
      }
    });
    const avgDays = empComplaints.length > 0 ? totalDays / empComplaints.length : null;
    return {
      id: emp.id,
      name: emp.firstName + ' ' + emp.lastName,
      email: emp.email,
      completedCount: empComplaints.length,
      avgResolution: avgDays,
    };
  });

  // Ayın çalışanı ve en kötü çalışanı bul
  const filteredStats = employeeStats.filter(e => e.completedCount > 0 && e.avgResolution !== null);
  const bestEmployee = filteredStats.length > 0 ? filteredStats.reduce((a, b) => (a.avgResolution < b.avgResolution ? a : b)) : null;
  const worstEmployee = filteredStats.length > 0 ? filteredStats.reduce((a, b) => (a.avgResolution > b.avgResolution ? a : b)) : null;
  const overallAvg =
    filteredStats.length > 0 ? (filteredStats.reduce((sum, e) => sum + e.avgResolution, 0) / filteredStats.length).toFixed(1) : '-';

  // OpenAI promptunu hazırla
  const getEmployeeAnalysisPrompt = () => {
    let prompt = 'Employee performance table:\n';
    filteredStats.forEach(e => {
      prompt += `- ${e.name}: ${e.completedCount} complaints resolved, average resolution time ${
        e.avgResolution ? e.avgResolution.toFixed(1) : '-'
      } days\n`;
    });
    prompt += `\nEmployee of the Month: ${bestEmployee ? bestEmployee.name : '-'}\n`;
    prompt += `Needs Coaching: ${worstEmployee ? worstEmployee.name : '-'}\n`;
    prompt += `Average Resolution Time: ${overallAvg} days\n`;
    prompt += '\nProvide an English summary with actionable recommendations. Focus on interpretation, do not rewrite the metrics.';
    return prompt;
  };

  // Modal açıldığında OpenAI çalışan analizi isteği (POST, dinamik prompt)
  useEffect(() => {
    if (employeeAnalysisModalOpen) {
      setEmployeeAIAnalysisLoading(true);
      setEmployeeAIAnalysisError(null);
      const prompt = getEmployeeAnalysisPrompt();
      axios
        .post('/api/openai/analyze-employee-performance', { prompt })
        .then(response => setEmployeeAIAnalysis(response.data))
        .catch(() => setEmployeeAIAnalysisError('SMS analysis could not be retrieved.'))
        .finally(() => setEmployeeAIAnalysisLoading(false));
    } else {
      setEmployeeAIAnalysis(null);
      setEmployeeAIAnalysisError(null);
    }
  }, [employeeAnalysisModalOpen, employees, complaints]);

  // Verileri yükle
  useEffect(() => {
    dispatch(getComplaints({}));
    dispatch(getCategories({}));

    // Memnuniyet oranını API'den al
    const fetchSatisfactionRate = async () => {
      setLoadingSatisfaction(true);
      try {
        const response = await axios.get('/api/satisfactions/average');
        if (response.data !== null) {
          // 5 üzerinden puanlamayı 100 üzerinden yüzdeye çevir
          const percentage = Math.round((response.data / 5) * 100);
          setSatisfactionRate(percentage);
        } else {
          setSatisfactionRate(0);
        }
      } catch (error) {
        console.error('Unable to fetch satisfaction rate:', error);
        setSatisfactionRate(0);
      } finally {
        setLoadingSatisfaction(false);
      }
    };

    fetchSatisfactionRate();
  }, [dispatch]);

  useEffect(() => {
    if (employeeAnalysisModalOpen) {
      dispatch(getEmployees({}));
      dispatch(getComplaints({}));
    }
  }, [employeeAnalysisModalOpen]);

  // OpenAI Dashboard analizini yükle
  const handleAIDashboardAnalysis = () => {
    dispatch(analyzeDashboard());
    setShowAIDashboardModal(true);
  };

  // Modal state
  const [showAIDashboardModal, setShowAIDashboardModal] = useState(false);
  const handleCloseAIDashboardModal = () => setShowAIDashboardModal(false);

  // Yükleniyor durumu
  const isLoading = loadingComplaints || loadingCategories || loadingSatisfaction;

  // Şikayetleri durumlarına göre filtrele
  const completedComplaints = complaints.filter(
    complaint => complaint.status === 'COMPLETED' && complaint.assignedEmployee && complaint.assignedEmployee.id,
  );
  const inProgressComplaints = complaints.filter(complaint => complaint.status === 'IN_PROGRESS');
  const pendingComplaints = complaints.filter(complaint => complaint.status === 'PENDING');

  // Kategorilere göre şikayet sayılarını hesapla
  const complaintsPerCategory = {};
  categories.forEach(category => {
    complaintsPerCategory[category.name] = complaints.filter(
      complaint => complaint.category && complaint.category.id === category.id,
    ).length;
  });

  // Kategorilere göre grafik verilerini oluştur
  const categoryData = {
    labels: Object.keys(complaintsPerCategory),
    datasets: [
      {
        label: 'Number of Complaints',
        data: Object.values(complaintsPerCategory),
        backgroundColor: [
          'rgba(255, 99, 132, 0.6)',
          'rgba(54, 162, 235, 0.6)',
          'rgba(255, 206, 86, 0.6)',
          'rgba(75, 192, 192, 0.6)',
          'rgba(153, 102, 255, 0.6)',
          'rgba(255, 159, 64, 0.6)',
        ],
        borderColor: [
          'rgba(255, 99, 132, 1)',
          'rgba(54, 162, 235, 1)',
          'rgba(255, 206, 86, 1)',
          'rgba(75, 192, 192, 1)',
          'rgba(153, 102, 255, 1)',
          'rgba(255, 159, 64, 1)',
        ],
        borderWidth: 1,
      },
    ],
  };

  // Son 6 aya göre şikayetleri grupla
  const getLastSixMonths = () => {
    const months = [];
    const monthsData = {};
    const resolvedMonthsData = {};

    for (let i = 5; i >= 0; i--) {
      const month = dayjs().subtract(i, 'month');
      const monthStr = month.format('MMMM');
      months.push(monthStr);
      monthsData[monthStr] = 0;
      resolvedMonthsData[monthStr] = 0;
    }

    complaints.forEach(complaint => {
      if (complaint.createdDate) {
        const complaintMonth = dayjs(complaint.createdDate).format('MMMM');
        if (months.includes(complaintMonth)) {
          monthsData[complaintMonth] = (monthsData[complaintMonth] || 0) + 1;

          if (complaint.status === 'COMPLETED') {
            resolvedMonthsData[complaintMonth] = (resolvedMonthsData[complaintMonth] || 0) + 1;
          }
        }
      }
    });

    return {
      months,
      monthsData: months.map(month => monthsData[month]),
      resolvedMonthsData: months.map(month => resolvedMonthsData[month]),
    };
  };

  const { months, monthsData, resolvedMonthsData } = getLastSixMonths();

  // Aylık grafik verileri
  const monthlyData = {
    labels: months,
    datasets: [
      {
        label: 'Filed Complaints',
        data: monthsData,
        fill: false,
        backgroundColor: 'rgba(75, 192, 192, 0.6)',
        borderColor: 'rgba(75, 192, 192, 1)',
        tension: 0.4,
      },
      {
        label: 'Resolved Complaints',
        data: resolvedMonthsData,
        fill: false,
        backgroundColor: 'rgba(54, 162, 235, 0.6)',
        borderColor: 'rgba(54, 162, 235, 1)',
        tension: 0.4,
      },
    ],
  };

  // Durum grafiği verileri
  const statusData = {
    labels: ['Pending', 'In Progress', 'Resolved'],
    datasets: [
      {
        label: 'Complaint Status',
        data: [pendingComplaints.length, inProgressComplaints.length, completedComplaints.length],
        backgroundColor: ['rgba(255, 206, 86, 0.6)', 'rgba(54, 162, 235, 0.6)', 'rgba(75, 192, 192, 0.6)'],
        borderColor: ['rgba(255, 206, 86, 1)', 'rgba(54, 162, 235, 1)', 'rgba(75, 192, 192, 1)'],
        borderWidth: 1,
      },
    ],
  };

  // Ortalama çözüm süresini hesapla (saatler içinde)
  const calculateAvgResolutionTime = () => {
    if (completedComplaints.length === 0) return 0;

    let totalDays = 0;
    let count = 0;

    completedComplaints.forEach(complaint => {
      if (complaint.createdDate && complaint.lastModifiedDate) {
        const created = new Date(complaint.createdDate);
        const resolved = new Date(complaint.lastModifiedDate);
        const diffDays = (resolved.getTime() - created.getTime()) / (1000 * 60 * 60 * 24); // Küsuratlı gün
        totalDays += diffDays;
        count++;
      }
    });

    return count > 0 ? totalDays / count : 0;
  };

  const avgResolutionTime = calculateAvgResolutionTime();
  const avgResolutionTimeFormatted = avgResolutionTime.toFixed(1);

  // Tamamlanma oranı
  const completionRate = complaints.length > 0 ? ((completedComplaints.length / complaints.length) * 100).toFixed(0) : 0;

  // Yüksek öncelikli şikayet oranı
  const highPriorityComplaints = complaints.filter(complaint => complaint.priority === 'HIGH');
  const highPriorityRate = complaints.length > 0 ? ((highPriorityComplaints.length / complaints.length) * 100).toFixed(0) : 0;

  // Son 5 şikayeti al
  const recentComplaints = [...complaints]
    .sort((a, b) => new Date(b.createdDate).getTime() - new Date(a.createdDate).getTime())
    .slice(0, 5);

  // Status labels
  const getStatusLabel = status => {
    switch (status) {
      case 'PENDING':
        return 'Pending';
      case 'IN_PROGRESS':
        return 'In Progress';
      case 'COMPLETED':
        return 'Resolved';
      default:
        return status;
    }
  };

  // Priority labels
  const getPriorityLabel = priority => {
    switch (priority) {
      case 'HIGH':
        return 'High';
      case 'MEDIUM':
        return 'Medium';
      case 'LOW':
        return 'Low';
      default:
        return priority;
    }
  };

  const [insightsOpen, setInsightsOpen] = useState(true);
  const [showCategoryChart, setShowCategoryChart] = useState(false);

  const getCreatedAtTimestamp = complaint => (complaint.createdDate ? new Date(complaint.createdDate).getTime() : 0);

  const tableComplaints = [...complaints].sort((a, b) => getCreatedAtTimestamp(b) - getCreatedAtTimestamp(a)).slice(0, 10);

  if (isLoading) {
    return (
      <div className="d-flex justify-content-center align-items-center" style={{ height: '70vh' }}>
        <div className="text-center">
          <Spinner color="primary" style={{ width: '3rem', height: '3rem' }} />
          <p className="mt-3">Loading dashboard data...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="dashboard-container">
      {/* Summary Cards */}
      <Row className="mb-4">
        <Col xl={3} md={6} className="mb-4">
          <Card className="dashboard-stat-card stat-total shadow-sm h-100">
            <CardBody>
              <div className="stat-item d-flex align-items-center">
                <div className="flex-grow-1">
                  <div className="stat-label text-uppercase">Total Complaints</div>
                  <div className="stat-value">{complaints.length}</div>
                </div>
                <div className="dashboard-card-icon">
                  <FontAwesomeIcon icon="clipboard-list" />
                </div>
              </div>
            </CardBody>
          </Card>
        </Col>

        <Col xl={3} md={6} className="mb-4">
          <Card className="dashboard-stat-card stat-resolved shadow-sm h-100">
            <CardBody>
              <div className="stat-item d-flex align-items-center">
                <div className="flex-grow-1">
                  <div className="stat-label text-uppercase">Resolved</div>
                  <div className="stat-value">{completedComplaints.length}</div>
                </div>
                <div className="dashboard-card-icon">
                  <FontAwesomeIcon icon="check" />
                </div>
              </div>
            </CardBody>
          </Card>
        </Col>

        <Col xl={3} md={6} className="mb-4">
          <Card className="dashboard-stat-card stat-inprogress shadow-sm h-100">
            <CardBody>
              <div className="stat-item d-flex align-items-center">
                <div className="flex-grow-1">
                  <div className="stat-label text-uppercase">In Progress</div>
                  <div className="stat-value">{inProgressComplaints.length}</div>
                </div>
                <div className="dashboard-card-icon">
                  <FontAwesomeIcon icon="sync" />
                </div>
              </div>
            </CardBody>
          </Card>
        </Col>

        <Col xl={3} md={6} className="mb-4">
          <Card className="dashboard-stat-card stat-pending shadow-sm h-100">
            <CardBody>
              <div className="stat-item d-flex align-items-center">
                <div className="flex-grow-1">
                  <div className="stat-label text-uppercase">Waiting</div>
                  <div className="stat-value">{pendingComplaints.length}</div>
                </div>
                <div className="dashboard-card-icon">
                  <FontAwesomeIcon icon="exclamation-triangle" />
                </div>
              </div>
            </CardBody>
          </Card>
        </Col>
      </Row>

      {/* Charts Row */}
      <Row className="mb-4 dashboard-charts-row align-items-stretch">
        <Col lg={7} className="mb-4">
          <Card className="card-panel shadow-sm chart-card h-100">
            <CardHeader className="card-panel-header">
              <h6 className="m-0 font-weight-bold">Monthly Complaint Volume</h6>
            </CardHeader>
            <CardBody className="chart-card-body">
              <Line data={monthlyData} options={{ maintainAspectRatio: false }} />
            </CardBody>
          </Card>
        </Col>

        <Col lg={5} className="mb-4">
          <Card className="card-panel shadow-sm chart-card h-100">
            <CardHeader className="card-panel-header">
              <h6 className="m-0 font-weight-bold">Complaint Status Split</h6>
            </CardHeader>
            <CardBody className="chart-card-body d-flex flex-column">
              <div className="flex-grow-1 d-flex align-items-center justify-content-center">
                <Doughnut data={statusData} options={{ maintainAspectRatio: false }} />
              </div>
              <div className="d-flex justify-content-between status-summary mt-3">
                <span>Pending</span>
                <span>{pendingComplaints.length}</span>
              </div>
              <div className="d-flex justify-content-between status-summary">
                <span>In Progress</span>
                <span>{inProgressComplaints.length}</span>
              </div>
              <div className="d-flex justify-content-between status-summary">
                <span>Resolved</span>
                <span>{completedComplaints.length}</span>
              </div>
            </CardBody>
          </Card>
        </Col>
      </Row>

      {/* Table + AI Insights */}
      <Row className="mb-4 dashboard-main-row align-items-stretch">
        <Col lg={8} className="mb-4">
          <Card className="card-panel shadow-sm table-card h-100">
            <CardHeader className="card-panel-header d-flex flex-column flex-sm-row justify-content-between align-items-sm-center gap-2">
              <div>
                <h6 className="m-0 font-weight-bold">Latest Complaints</h6>
                <small className="text-muted">Showing up to the most recent {tableComplaints.length} records</small>
              </div>
              <Button
                color="link"
                className="p-0 text-white d-flex align-items-center gap-1"
                onClick={() => setShowCategoryChart(prev => !prev)}
              >
                <FontAwesomeIcon icon={showCategoryChart ? 'chart-line' : 'chart-bar'} />
                {showCategoryChart ? 'Hide Category Split' : 'Show Category Split'}
              </Button>
            </CardHeader>
            <CardBody className="d-flex flex-column gap-3">
              <div className="table-card-metrics">
                <div className="metric">
                  <div className="metric-label">Average Resolution</div>
                  <div className="metric-value">{avgResolutionTimeFormatted} days</div>
                  <Progress value={Math.min(avgResolutionTime * 10, 100)} />
                </div>
                <div className="metric">
                  <div className="metric-label">Completion Rate</div>
                  <div className="metric-value">{completionRate}%</div>
                  <Progress value={Number(completionRate)} color="info" />
                </div>
                <div className="metric">
                  <div className="metric-label">High Priority</div>
                  <div className="metric-value">{highPriorityRate}%</div>
                  <Progress value={Number(highPriorityRate)} color="danger" />
                </div>
              </div>

              <Collapse isOpen={showCategoryChart}>
                <div className="category-chart-wrapper">
                  <Bar data={categoryData} options={{ maintainAspectRatio: false }} />
                </div>
              </Collapse>

              <div className="table-scroll-wrapper">
                {tableComplaints.length === 0 ? (
                  <div className="text-center p-3">
                    <FontAwesomeIcon icon="info-circle" className="text-info mb-2" size="2x" />
                    <p>No complaint records yet.</p>
                  </div>
                ) : (
                  <Table responsive hover className="dashboard-table latest-complaints-table align-middle">
                    <thead>
                      <tr>
                        <th>ID</th>
                        <th>Title</th>
                        <th>Category</th>
                        <th>Status</th>
                        <th>Priority</th>
                        <th>Date</th>
                        <th className="text-end">Actions</th>
                      </tr>
                    </thead>
                    <tbody>
                      {tableComplaints.map(complaint => (
                        <tr key={complaint.id}>
                          <td>
                            <Link to={`/complaint/${complaint.id}`} className="latest-complaint-id">
                              #{complaint.id}
                            </Link>
                          </td>
                          <td>
                            <Link to={`/complaint/${complaint.id}`} className="latest-complaint-title">
                              {complaint.title}
                            </Link>
                          </td>
                          <td>
                            {complaint.category ? (
                              <span className="chip chip-muted">{complaint.category.name}</span>
                            ) : (
                              <span className="chip chip-warning">Unassigned</span>
                            )}
                          </td>
                          <td>
                            <span className={`status-chip status-${(complaint.status || '').toLowerCase()}`}>
                              {getStatusLabel(complaint.status)}
                            </span>
                          </td>
                          <td>
                            <span className={`priority-chip priority-${(complaint.priority || '').toLowerCase()}`}>
                              {getPriorityLabel(complaint.priority)}
                            </span>
                          </td>
                          <td>{complaint.createdDate ? dayjs(complaint.createdDate).format('DD/MM/YYYY') : '-'}</td>
                          <td className="text-end">
                            <div className="sms-action-buttons">
                              <Link to={`/complaint/${complaint.id}`} className="sms-action-btn neutral">
                                <FontAwesomeIcon icon="eye" />
                                <span>View</span>
                              </Link>
                            </div>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </Table>
                )}
              </div>
              <div className="text-center mt-2">
                <Link to="/complaint" className="btn btn-dashboard-primary px-4">
                  View All Complaints
                </Link>
              </div>
            </CardBody>
          </Card>
        </Col>

        <Col lg={4} className="mb-4 d-flex flex-column gap-3">
          <Card className="card-panel shadow-sm ai-insights-card h-100">
            <CardHeader className="card-panel-header d-flex justify-content-between align-items-center gap-2">
              <h6 className="m-0 font-weight-bold">AI Insights</h6>
              <Button color="link" className="p-0 text-white" onClick={() => setInsightsOpen(prev => !prev)}>
                <FontAwesomeIcon icon={insightsOpen ? 'chevron-up' : 'chevron-down'} />
              </Button>
            </CardHeader>
            <CardBody className="d-flex flex-column gap-3">
              {openAILoading ? (
                <div className="text-center">
                  <Spinner color="light" />
                  <p className="mt-2 mb-0">SMS is analyzing...</p>
                </div>
              ) : openAIDashboard && openAIDashboard.overallSummary ? (
                <div className="ai-summary">
                  <pre>{openAIDashboard.overallSummary}</pre>
                </div>
              ) : (
                <p className="text-muted mb-0">Start an analysis to surface SMS narratives.</p>
              )}

              <Collapse isOpen={insightsOpen}>
                {openAIDashboard?.topIssues && openAIDashboard.topIssues.length > 0 ? (
                  <ListGroup className="ai-issue-list">
                    {openAIDashboard.topIssues.map((issue, index) => (
                      <ListGroupItem key={index} className="ai-issue-item rounded">
                        <FontAwesomeIcon icon="exclamation-circle" className="text-warning me-2" />
                        {issue}
                      </ListGroupItem>
                    ))}
                  </ListGroup>
                ) : (
                  <p className="text-muted mb-0">No insights highlighted.</p>
                )}
              </Collapse>

              <div className="d-flex flex-column gap-2 mt-auto">
                <Button
                  color="primary"
                  className="btn-dashboard-primary w-100"
                  onClick={handleAIDashboardAnalysis}
                  disabled={openAILoading}
                >
                  <FontAwesomeIcon icon="robot" className="me-2" />
                  SMS Complaint Analysis
                </Button>
                {account?.authorities?.includes('ROLE_ADMIN') && (
                  <Button color="secondary" className="btn-dashboard-outline w-100" onClick={toggleEmployeeAnalysisModal}>
                    <FontAwesomeIcon icon="users-cog" className="me-2" /> SMS Workforce Analysis
                  </Button>
                )}
              </div>
            </CardBody>
          </Card>
        </Col>
      </Row>

      <Modal isOpen={showAIDashboardModal} toggle={handleCloseAIDashboardModal}>
        <ModalHeader toggle={handleCloseAIDashboardModal}>SMS Complaint Analysis</ModalHeader>
        <ModalBody>
          {openAILoading ? (
            <div className="text-center p-4">
              <Spinner color="primary" />
              <p>Generating SMS insight...</p>
            </div>
          ) : openAIDashboard && openAIDashboard.overallSummary ? (
            <div className="p-3 bg-light rounded">
              <pre style={{ whiteSpace: 'pre-wrap' }}>{openAIDashboard.overallSummary}</pre>
            </div>
          ) : (
            <div className="text-center text-muted">No analysis data available yet.</div>
          )}
        </ModalBody>
        <ModalFooter>
          <Button color="secondary" onClick={handleCloseAIDashboardModal}>
            Close
          </Button>
        </ModalFooter>
      </Modal>

      {account?.authorities?.includes('ROLE_ADMIN') && (
        <Modal isOpen={employeeAnalysisModalOpen} toggle={toggleEmployeeAnalysisModal} size="lg">
          <ModalHeader toggle={toggleEmployeeAnalysisModal}>SMS Workforce Analysis</ModalHeader>
          <ModalBody>
            {employeeAIAnalysisLoading ? (
              <div className="text-center p-4">
                <Spinner color="primary" />
                <p>Synthesizing workforce insights...</p>
              </div>
            ) : employeeAIAnalysisError ? (
              <div className="alert alert-danger">{employeeAIAnalysisError}</div>
            ) : employeeAIAnalysis ? (
              <div className="mb-4">
                <h5>SMS Commentary</h5>
                <div className="p-3 bg-light rounded">
                  <pre style={{ whiteSpace: 'pre-wrap' }}>{employeeAIAnalysis.comment}</pre>
                </div>
              </div>
            ) : null}
            <h5 className="mb-3">Employee Performance Table</h5>
            <div className="table-responsive">
              <table className="table table-bordered align-middle">
                <thead className="table-light">
                  <tr>
                    <th>Full Name</th>
                    <th>Email</th>
                    <th>Resolved Complaints</th>
                    <th>Average Resolution Time (days)</th>
                  </tr>
                </thead>
                <tbody>
                  {employeeStats.map(emp => (
                    <tr key={emp.id}>
                      <td>{emp.name}</td>
                      <td>{emp.email}</td>
                      <td>{emp.completedCount}</td>
                      <td>{emp.avgResolution !== null ? emp.avgResolution.toFixed(1) : '-'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </ModalBody>
          <ModalFooter>
            <Button color="secondary" onClick={toggleEmployeeAnalysisModal}>
              Close
            </Button>
          </ModalFooter>
        </Modal>
      )}
    </div>
  );
};

export default Dashboard;
