import { useState } from 'react';
import { api } from '../api.js';

const EMPTY = { name: '', description: '', address: '', maxConsumption: '' };

export default function DevicesTab({ devices, users, run }) {
  const [form, setForm] = useState(EMPTY);
  const [editing, setEditing] = useState(null);

  const clients = users.filter((u) => u.role === 'CLIENT');
  const ownerName = (userId) => {
    const owner = users.find((u) => u.id === userId);
    return owner ? owner.username : '';
  };

  const change = (field) => (e) => setForm({ ...form, [field]: e.target.value });

  const edit = (device) => {
    setEditing(device);
    setForm({
      name: device.name,
      description: device.description || '',
      address: device.address || '',
      maxConsumption: device.maxConsumption,
    });
  };

  const reset = () => {
    setEditing(null);
    setForm(EMPTY);
  };

  const save = async (e) => {
    e.preventDefault();
    const device = {
      ...form,
      maxConsumption: form.maxConsumption === '' ? null : Number(form.maxConsumption),
      
      userId: editing ? editing.userId : null,
    };
    const ok = await run(() => (editing ? api.updateDevice(editing.id, device) : api.createDevice(device)));
    if (ok) reset();
  };

  const remove = (device) => {
    if (window.confirm('Delete device ' + device.name + '?')) {
      run(() => api.deleteDevice(device.id));
    }
  };

  // asocierea device - user
  const assign = (device, userId) => {
    run(() => (userId ? api.assignDevice(device.id, userId) : api.unassignDevice(device.id)));
  };

  return (
    <div className="grid">
      <section className="card">
        <h2>Devices</h2>
        <table>
          <thead>
            <tr>
              <th>Name</th>
              <th>ID</th>
              <th>Description</th>
              <th>Max consumption</th>
              <th>Assigned to</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {devices.map((d) => (
              <tr key={d.id}>
                <td>{d.name}</td>
                <td className="id">{d.id}</td>
                <td>{d.description}</td>
                <td>{d.maxConsumption}</td>
                <td>
                  <select value={d.userId || ''} onChange={(e) => assign(d, e.target.value)}>
                    <option value="">- not assigned -</option>
                    {clients.map((u) => (
                      <option key={u.id} value={u.id}>{u.username}</option>
                    ))}
                    {

                    }
                    {d.userId && !clients.some((u) => u.id === d.userId) && (
                      <option value={d.userId}>{ownerName(d.userId) || d.userId}</option>
                    )}
                  </select>
                </td>
                <td className="actions">
                  <button className="secondary" onClick={() => edit(d)}>Edit</button>
                  <button className="danger" onClick={() => remove(d)}>Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>

      <form className="card" onSubmit={save}>
        <h2>{editing ? 'Edit device' : 'New device'}</h2>
        <label>Name<input value={form.name} onChange={change('name')} /></label>
        <label>Description<input value={form.description} onChange={change('description')} /></label>
        <label>Address<input value={form.address} onChange={change('address')} /></label>
        <label>
          Max consumption (kWh)
          <input type="number" step="any" value={form.maxConsumption} onChange={change('maxConsumption')} />
        </label>
        <div className="actions">
          <button type="submit">{editing ? 'Save' : 'Create'}</button>
          {editing && <button type="button" className="secondary" onClick={reset}>Cancel</button>}
        </div>
      </form>
    </div>
  );
}
