import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { ToastProvider } from './context/ToastContext';
import { ToastContainer } from './components/shared/Toast';
import { Layout } from './components/Layout';
import { ProtectedRoute } from './components/ProtectedRoute';

import Login from './pages/Login';
import Register from './pages/Register';
import ProfilePage from './pages/ProfilePage';
import UnauthorizedPage from './pages/UnauthorizedPage';
import BuyerDashboard from './pages/BuyerDashboard';
import OrderDetailPage from './pages/OrderDetailPage';
import ManagerDashboard from './pages/ManagerDashboard';
import WarehouseDashboard from './pages/WarehouseDashboard';
import DeliveryDashboard from './pages/DeliveryDashboard';
import OwnerDashboard from './pages/OwnerDashboard';
import FulfillmentOrderDetail from './pages/FulfillmentOrderDetail';
import CatalogManagement from './pages/CatalogManagement';

function RoleRedirect() {
  const { user } = useAuth();
  const roles = user?.roles ?? [];
  if (roles.includes('OWNER'))           return <Navigate to="/owner" replace />;
  if (roles.includes('MANAGER'))         return <Navigate to="/manager" replace />;
  if (roles.includes('WAREHOUSE'))       return <Navigate to="/warehouse" replace />;
  if (roles.includes('DELIVERY'))        return <Navigate to="/delivery" replace />;
  if (roles.some(r => ['BUYER_LOCAL', 'BUYER_OVERSEAS'].includes(r))) return <Navigate to="/buyer" replace />;
  return <Navigate to="/login" replace />;
}

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <ToastProvider>
          <ToastContainer />
          <Routes>
            {/* Public */}
            <Route path="/login"    element={<Login />} />
            <Route path="/register" element={<Register />} />

            {/* Authenticated shell */}
            <Route element={<Layout />}>
              {/* Role-based redirect from root */}
              <Route element={<ProtectedRoute allowedRoles={['BUYER_LOCAL','BUYER_OVERSEAS','MANAGER','OWNER','WAREHOUSE','DELIVERY']} />}>
                <Route path="/" element={<RoleRedirect />} />
              </Route>

              {/* Profile — all authenticated roles */}
              <Route element={<ProtectedRoute allowedRoles={['BUYER_LOCAL','BUYER_OVERSEAS','MANAGER','OWNER','WAREHOUSE','DELIVERY']} />}>
                <Route path="/profile" element={<ProfilePage />} />
              </Route>

              {/* Buyer */}
              <Route element={<ProtectedRoute allowedRoles={['BUYER_LOCAL', 'BUYER_OVERSEAS']} />}>
                <Route path="/buyer" element={<BuyerDashboard />} />
                <Route path="/buyer/orders/:orderId" element={<OrderDetailPage />} />
              </Route>

              {/* Manager */}
              <Route element={<ProtectedRoute allowedRoles={['MANAGER', 'OWNER']} />}>
                <Route path="/manager" element={<ManagerDashboard />} />
                <Route path="/manager/catalog" element={<CatalogManagement />} />
              </Route>

              {/* Warehouse */}
              <Route element={<ProtectedRoute allowedRoles={['WAREHOUSE', 'OWNER']} />}>
                <Route path="/warehouse" element={<WarehouseDashboard />} />
                <Route path="/warehouse/orders/:orderId" element={<FulfillmentOrderDetail />} />
              </Route>

              {/* Delivery */}
              <Route element={<ProtectedRoute allowedRoles={['DELIVERY', 'OWNER']} />}>
                <Route path="/delivery" element={<DeliveryDashboard />} />
                <Route path="/delivery/orders/:orderId" element={<FulfillmentOrderDetail />} />
              </Route>

              {/* Owner */}
              <Route element={<ProtectedRoute allowedRoles={['OWNER']} />}>
                <Route path="/owner" element={<OwnerDashboard />} />
                <Route path="/owner/catalog" element={<CatalogManagement />} />
              </Route>
            </Route>

            {/* Misc */}
            <Route path="/unauthorized" element={<UnauthorizedPage />} />
            <Route path="*" element={<Navigate to="/login" replace />} />
          </Routes>
        </ToastProvider>
      </AuthProvider>
    </BrowserRouter>
  );
}

export default App;
