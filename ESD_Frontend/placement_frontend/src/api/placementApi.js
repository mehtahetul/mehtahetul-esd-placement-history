import api from './client';

/** Drops empty filter values so they are not sent as ?year=&domainId= */
function cleanParams(params) {
  return Object.fromEntries(
    Object.entries(params).filter(([, value]) => value !== '' && value !== null && value !== undefined),
  );
}

export const placementApi = {
  /** { organisations: [{id,name}], years: [2025,...], domains: [...], specialisations: [...], statuses: [...] } */
  getFilterOptions: () =>
    api.get('/api/v1/placement-history/filters').then((res) => res.data),

  /** params: organisationId, year, domainId, specialisationId, status (ALL|PLACED|UNPLACED), search */
  getPlacementHistory: (params) =>
    api.get('/api/v1/placement-history', { params: cleanParams(params) }).then((res) => res.data),

  /** { id, name, address, totalSelected, placements: [...], placementHistory: [...], currentAlumni: [...] } */
  getOrganisationDetails: (id) =>
    api.get(`/api/v1/organisations/${encodeURIComponent(id)}`).then((res) => res.data),
};
