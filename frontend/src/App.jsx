import { useState } from 'react';
import LoginPage from './pages/LoginPage.jsx';
import AdminPage from './pages/AdminPage.jsx';
import ClientPage from './pages/ClientPage.jsx';

function loadUser() {
  try {
    return JSON.parse(sessionStorage.getItem('user'));
  } catch {
    return null;
  }
}

export default function App() {
  const [user, setUser] = useState(loadUser);

  const onLogin = (loggedUser) => {
    sessionStorage.setItem('user', JSON.stringify(loggedUser));
    setUser(loggedUser);
  };

  const onLogout = () => {
    sessionStorage.removeItem('user');
    setUser(null);
  };

  if (!user) {
    return <LoginPage onLogin={onLogin} />;
  }

  return (
    <div className="app">
      <header className="topbar">
        <h1>Energy Management System</h1>
        <div>
          <span className="who">
            {user.name} <span className="badge">{user.role}</span>
          </span>
          <button className="secondary" onClick={onLogout}>Logout</button>
        </div>
      </header>
      <main>
        {/* role based pages: admins manage everything, clients only see their devices */}
        {user.role === 'ADMIN' ? <AdminPage /> : <ClientPage user={user} />}
      </main>
    </div>
  );
}
