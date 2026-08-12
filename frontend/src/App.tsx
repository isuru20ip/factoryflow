import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import { ProtectedRoute } from './components/ProtectedRoute';
import { Layout } from './components/Layout';
import Login from './pages/Login';
import BuyerDashboard from './pages/BuyerDashboard';
import ManagerDashboard from './pages/ManagerDashboard';

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>
          <Route path="/login" element={<Login />} />
          
          <Route element={<Layout />}>
            <Route element={<ProtectedRoute allowedRoles={['BUYER_LOCAL', 'BUYER_OVERSEAS']} />}>
              <Route path="/buyer" element={<BuyerDashboard />} />
            </Route>
            
            <Route element={<ProtectedRoute allowedRoles={['MANAGER', 'OWNER']} />}>
              <Route path="/manager" element={<ManagerDashboard />} />
            </Route>
          </Route>

          <Route path="*" element={<Navigate to="/login" replace />} />
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  );
}

export default App;
