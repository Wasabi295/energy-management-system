
const API = '/api';

async function request(method, path, body) {
  const response = await fetch(API + path, {
    method,
    headers: body ? { 'Content-Type': 'application/json' } : {},
    body: body ? JSON.stringify(body) : undefined,
  });
  const text = await response.text();
  const data = text ? JSON.parse(text) : null;
  if (!response.ok) {
    
    const details = data && data.details && data.details.length ? ': ' + data.details.join(', ') : '';
    throw new Error(((data && data.message) || 'Request failed (' + response.status + ')') + details);
  }
  return data;
}

export const api = {
  login: (username, password) => request('POST', '/users/login', { username, password }),

  getUsers: () => request('GET', '/users'),
  createUser: (user) => request('POST', '/users', user),
  updateUser: (id, user) => request('PUT', '/users/' + id, user),
  deleteUser: (id) => request('DELETE', '/users/' + id),

  getDevices: () => request('GET', '/devices'),
  getDevicesOfUser: (userId) => request('GET', '/devices/user/' + userId),
  createDevice: (device) => request('POST', '/devices', device),
  updateDevice: (id, device) => request('PUT', '/devices/' + id, device),
  deleteDevice: (id) => request('DELETE', '/devices/' + id),
  assignDevice: (deviceId, userId) => request('PUT', '/devices/' + deviceId + '/user/' + userId),
  unassignDevice: (deviceId) => request('DELETE', '/devices/' + deviceId + '/user'),
};
