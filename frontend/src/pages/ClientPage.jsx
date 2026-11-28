import { useEffect, useState } from 'react';
import { api } from '../api.js';

export default function ClientPage({ user }) {
  const [devices, setDevices] = useState([]);
  const [error, setError] = useState('');

  useEffect(() => {
    api.getDevicesOfUser(user.id).then(setDevices).catch((err) => setError(err.message));
  }, [user.id]);

  return (
    <section className="card">
      <h2>My devices</h2>
      {error && <p className="error">{error}</p>}
      {devices.length === 0 ? (
        <p>No devices are assigned to your account.</p>
      ) : (
        <table>
          <thead>
            <tr>
              <th>Name</th>
              <th>Description</th>
              <th>Address</th>
              <th>Max consumption (kWh)</th>
            </tr>
          </thead>
          <tbody>
            {devices.map((d) => (
              <tr key={d.id}>
                <td>{d.name}</td>
                <td>{d.description}</td>
                <td>{d.address}</td>
                <td>{d.maxConsumption}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  );
}
