import React, { useState, useEffect } from 'react';
import { MapContainer, TileLayer, Circle, Marker, Popup, CircleMarker, LayersControl, LayerGroup } from 'react-leaflet';
import { FontAwesomeIcon } from '@fortawesome/react-fontawesome';
import {
  Row,
  Col,
  Card,
  CardBody,
  CardHeader,
  Button,
  ButtonGroup,
  Badge,
  Table,
  Input,
  FormGroup,
  Label,
  Spinner,
  ListGroup,
  ListGroupItem,
  Collapse,
  Modal,
  ModalHeader,
  ModalBody,
  ModalFooter,
} from 'reactstrap';
import L from 'leaflet';
import 'leaflet/dist/leaflet.css';
import './map-view.scss';
import { useAppSelector, useAppDispatch } from 'app/config/store';
import { getEntities as getComplaints } from 'app/entities/complaint/complaint.reducer';
import { getEntities as getCategories } from 'app/entities/category/category.reducer';
import { analyzeMap } from 'app/shared/services/openai.service';

const { BaseLayer, Overlay } = LayersControl;

// Fix default leaflet icon paths
// eslint-disable-next-line @typescript-eslint/ban-ts-comment
// @ts-ignore
delete L.Icon.Default.prototype._getIconUrl;
L.Icon.Default.mergeOptions({
  iconRetinaUrl: 'content/images/layers-2x.png',
  iconUrl: 'content/images/layers.png',
  shadowUrl: 'content/images/marker-shadow.png',
});

const MapView = () => {
  const dispatch = useAppDispatch();
  const complaints = useAppSelector(state => state.complaint.entities);
  const categories = useAppSelector(state => state.category.entities);
  const loading = useAppSelector(state => state.complaint.loading);

  // OpenAI Dashboard analizi
  const openAIDashboard = useAppSelector(state => state.openai.dashboardEntity);
  const openAILoading = useAppSelector(state => state.openai.loading);

  const [selectedCategory, setSelectedCategory] = useState('All');
  const [selectedNeighborhood, setSelectedNeighborhood] = useState('All');
  const [heatmapPoints, setHeatmapPoints] = useState<Array<[number, number, number]>>([]);

  // Modal state
  const [isAIModalOpen, setIsAIModalOpen] = useState(false);

  // Collapse toggles for analysis panels
  const [isCriticalAreasOpen, setIsCriticalAreasOpen] = useState<boolean>(true);
  const [isPersonnelSuggestionsOpen, setIsPersonnelSuggestionsOpen] = useState<boolean>(true);
  const [isInfrastructurePrioritiesOpen, setIsInfrastructurePrioritiesOpen] = useState<boolean>(true);

  // Modal toggle fonksiyonu
  const toggleAIModal = () => setIsAIModalOpen(!isAIModalOpen);

  useEffect(() => {
    dispatch(getComplaints({}));
    dispatch(getCategories({}));
  }, [dispatch]);

  useEffect(() => {
    // Build heatmap points using complaints that have coordinates
    const points = complaints
      .filter(complaint => complaint.latitude && complaint.longitude)
      .map(complaint => [complaint.latitude as number, complaint.longitude as number, 1] as [number, number, number]);

    setHeatmapPoints(points);
  }, [complaints]);

  // Show AI modal automatically when analysis completes
  useEffect(() => {
    if (openAIDashboard && !openAILoading) {
      setIsAIModalOpen(true);
    }
  }, [openAIDashboard, openAILoading]);

  // Category renkleri
  const categoryColors = {
    Infrastructure: '#FF5733',
    Sanitation: '#33A8FF',
    Roads: '#33FF57',
    Parks: '#A833FF',
    Safety: '#FF33A8',
    Other: '#FFC733',
  };

  // Group complaints by neighborhood for quick stats
  const getNeighborhoodData = () => {
    const neighborhoodData: Record<string, any> = {};

    complaints.forEach(complaint => {
      if (complaint.neighborhood && complaint.latitude && complaint.longitude) {
        if (!neighborhoodData[complaint.neighborhood]) {
          neighborhoodData[complaint.neighborhood] = {
            name: complaint.neighborhood,
            complaints: {
              total: 0,
              categories: {},
            },
            center: [complaint.latitude, complaint.longitude],
          };
        }

        neighborhoodData[complaint.neighborhood].complaints.total++;

        if (complaint.category) {
          const categoryName = complaint.category.name;
          neighborhoodData[complaint.neighborhood].complaints.categories[categoryName] =
            (neighborhoodData[complaint.neighborhood].complaints.categories[categoryName] || 0) + 1;
        }
      }
    });

    return Object.values(neighborhoodData);
  };

  const neighborhoodData = getNeighborhoodData();

  // Calculate totals per category
  const getTotalsByCategory = () => {
    const result: Record<string, number> = {};

    categories.forEach(category => {
      const count = complaints.filter(c => c.category && c.category.id === category.id).length;
      result[category.name] = count;
    });

    return result;
  };

  const totalsByCategory = getTotalsByCategory();

  // Neighborhoodleri filtrele
  const filteredNeighborhoods = neighborhoodData.filter(neighborhood => {
    if (selectedCategory === 'All') {
      return true;
    }
    return neighborhood.complaints.categories[selectedCategory] > 0;
  });

  const getNeighborhoodMetric = neighborhood => {
    if (selectedCategory === 'All') {
      return neighborhood.complaints.total;
    }
    return neighborhood.complaints.categories[selectedCategory] || 0;
  };

  const displayedNeighborhoods = filteredNeighborhoods
    .filter(n => selectedNeighborhood === 'All' || selectedNeighborhood === n.name)
    .sort((a, b) => {
      const aValue = getNeighborhoodMetric(a);
      const bValue = getNeighborhoodMetric(b);
      return bValue - aValue;
    });

  const maxNeighborhoodMetric = displayedNeighborhoods.reduce((max, neighborhood) => Math.max(max, getNeighborhoodMetric(neighborhood)), 0);

  // Basic aggregation helpers
  const totalComplaints = complaints.length;

  // Adjust fill opacity by complaint density
  const getColorOpacity = (count: number, total: number) => {
    if (total === 0) return 0.1;
    const minOpacity = 0.1;
    const maxOpacity = 0.8;
    const ratio = count / total;
    return minOpacity + ratio * (maxOpacity - minOpacity);
  };

  // Default map center
  const cityCenter = [42.0225, 35.1508];

  // Trigger AI map analysis
  const handleAIMapAnalysis = () => {
    dispatch(analyzeMap());
  };

  if (loading) {
    return (
      <div className="d-flex justify-content-center align-items-center" style={{ height: '70vh' }}>
        <div className="text-center">
          <div className="spinner-border text-primary" role="status">
            <span className="visually-hidden">Loading...</span>
          </div>
          <p className="mt-3">Loading map data...</p>
        </div>
      </div>
    );
  }

  return (
    <div className="map-analytics">
      <div className="map-hero card-panel mb-4">
        <div className="map-hero-copy">
          <p className="map-hero-eyebrow">Situational Awareness</p>
          <h2>Complaint Distribution Map</h2>
          <p>Track density, categories, and staffing needs across every neighborhood from a single command surface.</p>
        </div>
        <div className="map-hero-actions">
          <Button color="primary" className="btn-dashboard-primary mb-2" onClick={handleAIMapAnalysis} disabled={openAILoading}>
            {openAILoading ? (
              <>
                <Spinner size="sm" className="me-2" /> SMS is analyzing...
              </>
            ) : (
              <>
                <FontAwesomeIcon icon="robot" className="me-2" /> Run SMS Map Insight
              </>
            )}
          </Button>
          <Button color="secondary" className="btn-dashboard-outline" onClick={() => setSelectedCategory('All')}>
            Reset Filters
          </Button>
        </div>
      </div>

      <Row className="mb-4">
        <Col md={6} lg={3} className="mb-3">
          <Card className="map-stat-card">
            <CardBody className="d-flex flex-column align-items-center justify-content-center text-center">
              <p className="stat-label">Total Complaints</p>
              <div className="stat-value">{totalComplaints}</div>
              <div className="stat-caption">
                {neighborhoodData.length > 0 ? `Across ${neighborhoodData.length} neighborhoods` : 'Total records'}
              </div>
            </CardBody>
          </Card>
        </Col>

        <Col md={6} lg={3} className="mb-3">
          <Card className="map-panel">
            <CardHeader className="map-panel-header">
              <h6 className="m-0 font-weight-bold">Category Filter</h6>
            </CardHeader>
            <CardBody>
              <FormGroup>
                <Input type="select" value={selectedCategory} onChange={e => setSelectedCategory(e.target.value)}>
                  <option value="All">All Categories</option>
                  {categories.map(category => (
                    <option key={category.id} value={category.name}>
                      {category.name}
                    </option>
                  ))}
                </Input>
              </FormGroup>
            </CardBody>
          </Card>
        </Col>

        <Col md={6} lg={3} className="mb-3">
          <Card className="map-panel">
            <CardHeader className="map-panel-header">
              <h6 className="m-0 font-weight-bold">Neighborhood Filter</h6>
            </CardHeader>
            <CardBody>
              <FormGroup>
                <Input type="select" value={selectedNeighborhood} onChange={e => setSelectedNeighborhood(e.target.value)}>
                  <option value="All">All Neighborhoods</option>
                  {neighborhoodData.map(neighborhood => (
                    <option key={neighborhood.name} value={neighborhood.name}>
                      {neighborhood.name}
                    </option>
                  ))}
                </Input>
              </FormGroup>
            </CardBody>
          </Card>
        </Col>

        <Col md={6} lg={3} className="mb-3">
          <Card className="map-panel">
            <CardHeader className="map-panel-header">
              <h6 className="m-0 font-weight-bold">Category Breakdown</h6>
            </CardHeader>
            <CardBody>
              <div className="d-flex flex-wrap">
                {Object.entries(totalsByCategory).map(([category, count]) => (
                  <button
                    key={category}
                    type="button"
                    className={`category-chip ${selectedCategory === category ? 'active' : ''}`}
                    onClick={() => setSelectedCategory(category === selectedCategory ? 'All' : category)}
                  >
                    <span className="chip-color" style={{ background: categoryColors[category] || '#777' }}></span>
                    {category}
                    <span className="chip-count">{count}</span>
                  </button>
                ))}
              </div>
            </CardBody>
          </Card>
        </Col>
      </Row>

      <Row>
        <Col lg={7}>
          <Card className="map-panel mb-4">
            <CardHeader className="map-panel-header">
              <h6 className="m-0 font-weight-bold">Complaint Heatmap</h6>
            </CardHeader>
            <CardBody>
              <div style={{ height: '600px' }}>
                <MapContainer center={cityCenter as [number, number]} zoom={13} style={{ height: '100%', width: '100%' }}>
                  <TileLayer
                    attribution='&amp;copy <a href="http://osm.org/copyright">OpenStreetMap</a> contributors'
                    url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
                  />

                  <LayersControl position="topright">
                    <BaseLayer checked name="OpenStreetMap">
                      <TileLayer
                        attribution='&amp;copy <a href="http://osm.org/copyright">OpenStreetMap</a> contributors'
                        url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
                      />
                    </BaseLayer>

                    <BaseLayer name="Satellite View">
                      <TileLayer
                        url="https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}"
                        attribution='&amp;copy <a href="https://www.esri.com">Esri</a>'
                      />
                    </BaseLayer>

                    <Overlay checked name="Neighborhoods">
                      <LayerGroup>
                        {filteredNeighborhoods.map(
                          neighborhood =>
                            (selectedNeighborhood === 'All' || selectedNeighborhood === neighborhood.name) && (
                              <Circle
                                key={neighborhood.name}
                                center={neighborhood.center as [number, number]}
                                pathOptions={{
                                  fillColor: '#FF5733',
                                  fillOpacity: getColorOpacity(
                                    selectedCategory === 'All'
                                      ? neighborhood.complaints.total
                                      : neighborhood.complaints.categories[selectedCategory] || 0,
                                    selectedCategory === 'All' ? totalComplaints : totalsByCategory[selectedCategory] || 1,
                                  ),
                                  color: '#FF5733',
                                }}
                                radius={500}
                              >
                                <Popup>
                                  <div>
                                    <h5>{neighborhood.name}</h5>
                                    <p>
                                      Total Complaints: <strong>{neighborhood.complaints.total}</strong>
                                    </p>
                                    <p className="mb-1">Category Breakdown:</p>
                                    <ul className="pl-3">
                                      {Object.entries(neighborhood.complaints.categories).map(([category, count]) => (
                                        <li key={category}>
                                          <span style={{ color: categoryColors[category] || '#000' }}>{category}</span>: {count as number}
                                        </li>
                                      ))}
                                    </ul>
                                  </div>
                                </Popup>
                              </Circle>
                            ),
                        )}
                      </LayerGroup>
                    </Overlay>

                    <Overlay name="Complaints">
                      <LayerGroup>
                        {complaints
                          .filter(
                            complaint =>
                              complaint.latitude &&
                              complaint.longitude &&
                              (selectedCategory === 'All' || (complaint.category && complaint.category.name === selectedCategory)) &&
                              (selectedNeighborhood === 'All' || complaint.neighborhood === selectedNeighborhood),
                          )
                          .map(complaint => (
                            <Marker key={complaint.id} position={[complaint.latitude, complaint.longitude] as [number, number]}>
                              <Popup>
                                <div>
                                  <h5>{complaint.title}</h5>
                                  <p>
                                    {complaint.description ? complaint.description.substring(0, 100) + '...' : 'No description provided'}
                                  </p>
                                  <p>
                                    <strong>Category:</strong> {complaint.category ? complaint.category.name : 'Unknown'}
                                    <br />
                                    <strong>Status:</strong> {complaint.status}
                                    <br />
                                    <strong>Priority:</strong> {complaint.priority}
                                  </p>
                                  <Button color="primary" size="sm" tag="a" href={`/complaint/${complaint.id}`} target="_blank">
                                    View Details
                                  </Button>
                                </div>
                              </Popup>
                            </Marker>
                          ))}
                      </LayerGroup>
                    </Overlay>
                  </LayersControl>
                </MapContainer>
              </div>
            </CardBody>
          </Card>

          {/* SMS helper card */}
          <Card className="ai-map-card mb-4">
            <CardBody className="d-flex flex-column flex-lg-row align-items-center justify-content-between">
              <div>
                <p className="map-hero-eyebrow mb-1">SMS Assistant</p>
                <h5>SMS Map Analysis</h5>
                <p className="mb-0 text-muted">Generate regional insights and staffing suggestions using the live complaint data.</p>
              </div>
              <Button color="primary" className="btn-dashboard-primary mt-3 mt-lg-0" onClick={handleAIMapAnalysis} disabled={openAILoading}>
                {openAILoading ? (
                  <>
                    <Spinner size="sm" className="me-2" /> Analyzing with SMS...
                  </>
                ) : (
                  <>
                    <FontAwesomeIcon icon="robot" className="me-2" /> Run SMS Analysis
                  </>
                )}
              </Button>
            </CardBody>
          </Card>

          {/* SMS modal */}
          <Modal isOpen={isAIModalOpen && openAIDashboard != null} toggle={toggleAIModal} size="lg" className="ai-analysis-modal">
            <ModalHeader toggle={toggleAIModal} className="bg-success text-white">
              <FontAwesomeIcon icon="chart-line" className="me-2" /> SMS Map Analysis Summary
            </ModalHeader>
            <ModalBody className="p-4">
              {openAIDashboard && (
                <div className="mb-0">
                  <h5 className="border-bottom pb-2 text-success mb-3">
                    <FontAwesomeIcon icon="info-circle" className="me-2" />
                    Overall Insight
                  </h5>
                  <p className="p-3 bg-light rounded shadow-sm">{openAIDashboard.overallSummary}</p>
                </div>
              )}
            </ModalBody>
            <ModalFooter>
              <Button color="secondary" onClick={toggleAIModal}>
                Close
              </Button>
            </ModalFooter>
          </Modal>
        </Col>

        <Col lg={5}>
          <Card className="map-panel mb-4">
            <CardHeader className="map-panel-header">
              <h6 className="m-0 font-weight-bold">Neighborhood Complaints</h6>
            </CardHeader>
            <CardBody>
              {displayedNeighborhoods.length === 0 ? (
                <div className="text-center text-muted py-4">No neighborhood data for the selected filters.</div>
              ) : (
                <div className="neighborhood-list">
                  {displayedNeighborhoods.map(neighborhood => {
                    const metric = getNeighborhoodMetric(neighborhood);
                    const ratio = maxNeighborhoodMetric > 0 ? (metric / maxNeighborhoodMetric) * 100 : 0;
                    return (
                      <button
                        key={neighborhood.name}
                        type="button"
                        className={`neighborhood-row ${selectedNeighborhood === neighborhood.name ? 'active' : ''}`}
                        onClick={() => setSelectedNeighborhood(selectedNeighborhood === neighborhood.name ? 'All' : neighborhood.name)}
                      >
                        <div className="neighborhood-row-header">
                          <div>
                            <p className="neighborhood-name mb-0">{neighborhood.name}</p>
                            <p className="neighborhood-meta mb-0">
                              {selectedCategory === 'All'
                                ? `${neighborhood.complaints.total} total complaints`
                                : `${metric} in ${selectedCategory}`}
                            </p>
                          </div>
                          <span className="count-chip">{neighborhood.complaints.total}</span>
                        </div>
                        <div className="neighborhood-progress">
                          <div className="progress-bar-fill" style={{ width: `${ratio}%` }}></div>
                        </div>
                      </button>
                    );
                  })}
                </div>
              )}
            </CardBody>
          </Card>

          <Card className="map-panel mb-4">
            <CardHeader className="map-panel-header">
              <h6 className="m-0 font-weight-bold">
                <FontAwesomeIcon icon="info-circle" className="me-2" /> How to Use the Map
              </h6>
            </CardHeader>
            <CardBody>
              <ul className="map-guidelines">
                <li>Neighborhoods are represented by colored circles whose radius indicates complaint density.</li>
                <li>Click any circle to view details for that neighborhood.</li>
                <li>Use the top-right controls to switch basemaps or toggle complaint markers.</li>
                <li>Filter the data by category or neighborhood using the panels above.</li>
                <li>The &quot;Complaints&quot; layer displays every complaint as a marker with quick details.</li>
              </ul>
            </CardBody>
          </Card>
        </Col>
      </Row>
    </div>
  );
};

export default MapView;
