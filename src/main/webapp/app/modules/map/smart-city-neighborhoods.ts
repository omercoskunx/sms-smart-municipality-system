// Sample smart-city neighborhood data used for demos and analytics widgets
export const smartCityNeighborhoods = [
  {
    id: 1,
    name: 'Central Square',
    center: [42.028233, 35.149792],
    color: '#FF5733',
    complaints: {
      total: 45,
      categories: {
        Infrastructure: 18,
        Sanitation: 12,
        Roads: 8,
        Parks: 3,
        Safety: 2,
        Other: 2,
      },
    },
  },
  {
    id: 2,
    name: 'Riverside District',
    center: [42.025798, 35.142883],
    color: '#33A8FF',
    complaints: {
      total: 32,
      categories: {
        Infrastructure: 10,
        Sanitation: 8,
        Roads: 7,
        Parks: 4,
        Safety: 2,
        Other: 1,
      },
    },
  },
  {
    id: 3,
    name: 'Harbor View',
    center: [42.02926, 35.161343],
    color: '#33FF57',
    complaints: {
      total: 28,
      categories: {
        Infrastructure: 8,
        Sanitation: 6,
        Roads: 6,
        Parks: 5,
        Safety: 2,
        Other: 1,
      },
    },
  },
  {
    id: 4,
    name: 'Innovation Park',
    center: [42.033577, 35.145973],
    color: '#A833FF',
    complaints: {
      total: 35,
      categories: {
        Infrastructure: 12,
        Sanitation: 9,
        Roads: 6,
        Parks: 4,
        Safety: 3,
        Other: 1,
      },
    },
  },
  {
    id: 5,
    name: 'Heritage Quarter',
    center: [42.022676, 35.14254],
    color: '#FF33A8',
    complaints: {
      total: 25,
      categories: {
        Infrastructure: 7,
        Sanitation: 5,
        Roads: 5,
        Parks: 3,
        Safety: 4,
        Other: 1,
      },
    },
  },
  {
    id: 6,
    name: 'Skyline Ridge',
    center: [42.027866, 35.145931],
    color: '#FFC733',
    complaints: {
      total: 42,
      categories: {
        Infrastructure: 15,
        Sanitation: 10,
        Roads: 8,
        Parks: 5,
        Safety: 3,
        Other: 1,
      },
    },
  },
  {
    id: 7,
    name: 'Garden Hills',
    center: [42.016193, 35.137733],
    color: '#33FFE0',
    complaints: {
      total: 22,
      categories: {
        Infrastructure: 5,
        Sanitation: 6,
        Roads: 4,
        Parks: 3,
        Safety: 2,
        Other: 2,
      },
    },
  },
  {
    id: 8,
    name: 'Tech Valley',
    center: [42.028653, 35.155841],
    color: '#DDFF33',
    complaints: {
      total: 30,
      categories: {
        Infrastructure: 10,
        Sanitation: 7,
        Roads: 5,
        Parks: 4,
        Safety: 3,
        Other: 1,
      },
    },
  },
  {
    id: 9,
    name: 'Lakeside West',
    center: [42.019905, 35.150093],
    color: '#33D4FF',
    complaints: {
      total: 27,
      categories: {
        Infrastructure: 9,
        Sanitation: 7,
        Roads: 4,
        Parks: 3,
        Safety: 2,
        Other: 2,
      },
    },
  },
  {
    id: 10,
    name: 'Market District',
    center: [42.032257, 35.155144],
    color: '#FF9333',
    complaints: {
      total: 33,
      categories: {
        Infrastructure: 11,
        Sanitation: 9,
        Roads: 6,
        Parks: 4,
        Safety: 2,
        Other: 1,
      },
    },
  },
  {
    id: 11,
    name: 'University Ridge',
    center: [42.036254, 35.158735],
    color: '#8C33FF',
    complaints: {
      total: 38,
      categories: {
        Infrastructure: 13,
        Sanitation: 11,
        Roads: 7,
        Parks: 4,
        Safety: 2,
        Other: 1,
      },
    },
  },
  {
    id: 12,
    name: 'Northgate',
    center: [42.040125, 35.163452],
    color: '#33FF8C',
    complaints: {
      total: 29,
      categories: {
        Infrastructure: 9,
        Sanitation: 8,
        Roads: 5,
        Parks: 3,
        Safety: 3,
        Other: 1,
      },
    },
  },
  {
    id: 13,
    name: 'Eastwood',
    center: [42.042658, 35.151327],
    color: '#FF3393',
    complaints: {
      total: 31,
      categories: {
        Infrastructure: 10,
        Sanitation: 8,
        Roads: 7,
        Parks: 3,
        Safety: 2,
        Other: 1,
      },
    },
  },
];

export const categoryColors = {
  Infrastructure: '#FF5733',
  Sanitation: '#33A8FF',
  Roads: '#33FF57',
  Parks: '#A833FF',
  Safety: '#FF33A8',
  Other: '#FFC733',
};

export const smartCityCenter = [42.027233, 35.151165];

export const generateHeatmapPoints = () => {
  const points = [];

  smartCityNeighborhoods.forEach(neighborhood => {
    const { center, complaints } = neighborhood;
    const [lat, lng] = center;

    for (let i = 0; i < complaints.total; i++) {
      const randomLat = lat + (Math.random() - 0.5) * 0.01;
      const randomLng = lng + (Math.random() - 0.5) * 0.01;
      points.push([randomLat, randomLng, 0.5]);
    }
  });

  return points;
};

export const getTotalComplaintsByCategory = () => {
  const totals = {
    Infrastructure: 0,
    Sanitation: 0,
    Roads: 0,
    Parks: 0,
    Safety: 0,
    Other: 0,
  };

  smartCityNeighborhoods.forEach(neighborhood => {
    Object.entries(neighborhood.complaints.categories).forEach(([category, count]) => {
      totals[category] += count;
    });
  });

  return totals;
};
