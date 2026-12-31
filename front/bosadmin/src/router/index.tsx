import { createBrowserRouter, Navigate } from 'react-router-dom'
import Layout from '@/layouts'
import About from '@/pages/About'
import Dashboard from '@/pages/Dashboard'
import Login from '@/pages/Login'
import NotFound from '@/pages/NotFound'
import OpenApiManage from '@/pages/Process/OpenApi'
import RoleManage from '@/pages/System/Role'
import UserManage from '@/pages/System/User'

export const router = createBrowserRouter([
  {
    path: '/login',
    element: <Login />,
  },
  {
    path: '/',
    element: <Layout />,
    children: [
      { index: true, element: <Navigate to="/dashboard" replace /> },
      { path: 'dashboard', element: <Dashboard /> },
      {
        path: 'process',
        children: [
          { index: true, element: <Navigate to="/process/open-api" replace /> },
          { path: 'open-api', element: <OpenApiManage /> },
        ],
      },
      {
        path: 'system',
        children: [
          { index: true, element: <Navigate to="/system/user" replace /> },
          { path: 'user', element: <UserManage /> },
          { path: 'role', element: <RoleManage /> },
        ],
      },
      { path: 'about', element: <About /> },
    ],
  },
  {
    path: '*',
    element: <NotFound />,
  },
])
