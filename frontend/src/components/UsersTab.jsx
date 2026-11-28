import { useState } from 'react';
import { api } from '../api.js';

const EMPTY = { username: '', password: '', name: '', email: '', address: '', role: 'CLIENT' };

export default function UsersTab({ users, run }) {
  const [form, setForm] = useState(EMPTY);
  const [editingId, setEditingId] = useState(null);

  const change = (field) => (e) => setForm({ ...form, [field]: e.target.value });

  const edit = (user) => {
    setEditingId(user.id);
    // the password is never sent by the backend; empty means "keep the current one"
    setForm({ ...EMPTY, ...user, email: user.email || '', address: user.address || '', password: '' });
  };

  const reset = () => {
    setEditingId(null);
    setForm(EMPTY);
  };

  const save = async (e) => {
    e.preventDefault();
    const user = { ...form, email: form.email || null };
    const ok = await run(() => (editingId ? api.updateUser(editingId, user) : api.createUser(user)));
    if (ok) reset();
  };

  const remove = (user) => {
    if (window.confirm('Delete user ' + user.username + '?')) {
      run(() => api.deleteUser(user.id));
    }
  };

  return (
    <div className="grid">
      <section className="card">
        <h2>Users</h2>
        <table>
          <thead>
            <tr>
              <th>Username</th>
              <th>Name</th>
              <th>Email</th>
              <th>Role</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            {users.map((u) => (
              <tr key={u.id}>
                <td>{u.username}</td>
                <td>{u.name}</td>
                <td>{u.email}</td>
                <td>{u.role}</td>
                <td className="actions">
                  <button className="secondary" onClick={() => edit(u)}>Edit</button>
                  <button className="danger" onClick={() => remove(u)}>Delete</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>

      <form className="card" onSubmit={save}>
        <h2>{editingId ? 'Edit user' : 'New user'}</h2>
        <label>Username<input value={form.username} onChange={change('username')} /></label>
        <label>
          Password {editingId && <small>(leave empty to keep it)</small>}
          <input type="password" value={form.password} onChange={change('password')} />
        </label>
        <label>Name<input value={form.name} onChange={change('name')} /></label>
        <label>Email<input value={form.email} onChange={change('email')} /></label>
        <label>Address<input value={form.address} onChange={change('address')} /></label>
        <label>
          Role
          <select value={form.role} onChange={change('role')}>
            <option value="CLIENT">CLIENT</option>
            <option value="ADMIN">ADMIN</option>
          </select>
        </label>
        <div className="actions">
          <button type="submit">{editingId ? 'Save' : 'Create'}</button>
          {editingId && <button type="button" className="secondary" onClick={reset}>Cancel</button>}
        </div>
      </form>
    </div>
  );
}
