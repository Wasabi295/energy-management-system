import { useEffect, useState } from 'react';
import { api } from '../api.js';
import UsersTab from '../components/UsersTab.jsx';
import DevicesTab from '../components/DevicesTab.jsx';

export default function AdminPage() {
  const [tab, setTab] = useState('users');
  const [users, setUsers] = useState([]);
  const [devices, setDevices] = useState([]);
  const [error, setError] = useState('');

  // both tabs need both lists (devices show their owner, users are needed for assignment)
  const reload = async () => {
    try {
      const [u, d] = await Promise.all([api.getUsers(), api.getDevices()]);
      setUsers(u);
      setDevices(d);
      setError('');
    } catch (err) {
      setError(err.message);
    }
  };

  useEffect(() => {
    reload();
  }, []);

  // runs an API call, shows its error (if any) and refreshes the data
  const run = async (action) => {
    try {
      await action();
      await reload();
      return true;
    } catch (err) {
      setError(err.message);
      return false;
    }
  };

  return (
    <>
      <nav className="tabs">
        <button className={tab === 'users' ? 'active' : ''} onClick={() => setTab('users')}>
          Users ({users.length})
        </button>
        <button className={tab === 'devices' ? 'active' : ''} onClick={() => setTab('devices')}>
          Devices ({devices.length})
        </button>
      </nav>
      {error && <p className="error">{error}</p>}
      {tab === 'users' ? (
        <UsersTab users={users} run={run} />
      ) : (
        <DevicesTab devices={devices} users={users} run={run} />
      )}
    </>
  );
}
