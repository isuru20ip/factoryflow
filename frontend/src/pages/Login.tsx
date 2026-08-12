import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

export default function Login() {
  const [username, setUsername] = useState('buyer1');
  const [password, setPassword] = useState('FactoryFlow123!');
  const [error, setError] = useState('');
  const navigate = useNavigate();
  const { login } = useAuth();

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    try {
      const res = await fetch('/api/v1/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, password })
      });
      
      if (!res.ok) throw new Error('Login failed');
      
      const data = await res.json();
      login(data.accessToken, data.roles);
      
      if (data.roles.includes('MANAGER')) {
        navigate('/manager');
      } else {
        navigate('/buyer');
      }
    } catch (err) {
      setError('Invalid credentials');
    }
  };

  return (
    <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: '100vh', background: '#1a1a1a' }}>
      <div className="card" style={{ width: '400px', textAlign: 'center' }}>
        <h2 style={{ marginBottom: '2rem' }}>FactoryFlow Login</h2>
        {error && <div style={{ color: '#ff4646', marginBottom: '1rem' }}>{error}</div>}
        <form onSubmit={handleSubmit}>
          <input 
            className="input" 
            value={username} 
            onChange={e => setUsername(e.target.value)} 
            placeholder="Username" 
          />
          <input 
            className="input" 
            type="password" 
            value={password} 
            onChange={e => setPassword(e.target.value)} 
            placeholder="Password" 
          />
          <button type="submit" className="btn" style={{ width: '100%' }}>Login</button>
        </form>
        
        <div style={{ marginTop: '2rem', textAlign: 'left', fontSize: '0.9rem', color: '#888' }}>
          <p>Test Accounts:</p>
          <ul style={{ paddingLeft: '1.2rem' }}>
            <li>buyer1 / FactoryFlow123!</li>
            <li>manager / FactoryFlow123!</li>
          </ul>
        </div>
      </div>
    </div>
  );
}
