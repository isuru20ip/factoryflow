import { Outlet, NavLink, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { Factory, LogOut, ShoppingCart, Settings, Truck, Package, BarChart3 } from 'lucide-react';

interface NavItem { to: string; label: string; icon: React.ReactNode }

function getRoleNav(roles: string[]): NavItem[] {
  const nav: NavItem[] = [];
  if (roles.some(r => ['BUYER_LOCAL', 'BUYER_OVERSEAS'].includes(r))) {
    nav.push({ to: '/buyer', label: 'My Orders', icon: <ShoppingCart size={16} /> });
  }
  if (roles.some(r => ['MANAGER', 'OWNER'].includes(r))) {
    nav.push({ to: '/manager', label: 'Manager', icon: <Settings size={16} /> });
    nav.push({ to: `/${roles.includes('OWNER') ? 'owner' : 'manager'}/catalog`, label: 'Catalog', icon: <Package size={16} /> });
  }
  if (roles.some(r => ['WAREHOUSE', 'OWNER'].includes(r))) {
    nav.push({ to: '/warehouse', label: 'Warehouse', icon: <Package size={16} /> });
  }
  if (roles.some(r => ['DELIVERY', 'OWNER'].includes(r))) {
    nav.push({ to: '/delivery', label: 'Delivery', icon: <Truck size={16} /> });
  }
  if (roles.includes('OWNER')) {
    nav.push({ to: '/owner', label: 'Overview', icon: <BarChart3 size={16} /> });
  }
  return nav;
}

export function Layout() {
  const { user, signOut } = useAuth();
  const navigate = useNavigate();
  const navItems = getRoleNav(user?.roles ?? []);
  const initials = user?.username?.slice(0, 2).toUpperCase() ?? '??';

  const handleLogout = () => {
    signOut();
    navigate('/login');
  };

  return (
    <div className="app-shell">
      {/* Sidebar */}
      <aside className="sidebar">
        <div className="sidebar-logo">
          <Factory size={28} color="var(--accent)" />
          <span>FactoryFlow</span>
        </div>

        <nav className="sidebar-nav">
          {navItems.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}
            >
              {item.icon}
              {item.label}
            </NavLink>
          ))}
        </nav>

        <div className="sidebar-footer">
          <NavLink to="/profile" className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}>
            <div className="avatar">{initials}</div>
            <div className="sidebar-user">
              <span className="sidebar-username">{user?.username}</span>
              <span className="sidebar-role">{user?.roles?.[0]?.replace('_', ' ')}</span>
            </div>
          </NavLink>
          <button className="btn btn-icon sidebar-logout" onClick={handleLogout} title="Log out">
            <LogOut size={16} />
          </button>
        </div>
      </aside>

      {/* Main content */}
      <main className="main-content">
        <Outlet />
      </main>
    </div>
  );
}
