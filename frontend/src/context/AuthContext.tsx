import React, { createContext, useContext, useState, useCallback } from 'react';
import type { UserResponse, RoleName } from '../lib/types';


interface AuthContextType {
  user: UserResponse | null;
  accessToken: string | null;
  isAuthenticated: boolean;
  hasRole: (...roles: RoleName[]) => boolean;
  signIn: (accessToken: string, refreshToken: string, user: UserResponse) => void;
  signOut: () => void;
  updateUser: (user: UserResponse) => void;
}

const AuthContext = createContext<AuthContextType | null>(null);

function loadUser(): UserResponse | null {
  try {
    const raw = localStorage.getItem('user');
    return raw ? (JSON.parse(raw) as UserResponse) : null;
  } catch {
    return null;
  }
}

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [user, setUser] = useState<UserResponse | null>(loadUser);
  const [accessToken, setAccessToken] = useState<string | null>(null);

  React.useEffect(() => {
    import('../lib/api').then(({ api }) => {
      api.me()
        .then((u) => {
          setUser(u);
          localStorage.setItem('user', JSON.stringify(u));
          setAccessToken('dummy-token'); // just for isAuthenticated flag
        })
        .catch(() => {
          setUser(null);
          localStorage.removeItem('user');
          setAccessToken(null);
        });
    });
  }, []);

  const signIn = useCallback(
    (_access: string, _refresh: string, userData: UserResponse) => {
      localStorage.setItem('user', JSON.stringify(userData));
      setAccessToken('dummy-token');
      setUser(userData);
    },
    [],
  );

  const signOut = useCallback(() => {
    import('../lib/api').then(({ api }) => {
      api.logout().catch(() => {}).finally(() => {
        localStorage.removeItem('user');
        setAccessToken(null);
        setUser(null);
      });
    });
  }, []);

  const updateUser = useCallback((userData: UserResponse) => {
    localStorage.setItem('user', JSON.stringify(userData));
    setUser(userData);
  }, []);

  const hasRole = useCallback(
    (...roles: RoleName[]) => {
      if (!user) return false;
      return user.roles.some((r) => roles.includes(r));
    },
    [user],
  );

  return (
    <AuthContext.Provider
      value={{ user, accessToken, isAuthenticated: !!user, hasRole, signIn, signOut, updateUser }}
    >
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = (): AuthContextType => {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within <AuthProvider>');
  return ctx;
};
