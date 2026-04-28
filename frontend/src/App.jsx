import React from 'react'
import { Routes, Route, Navigate } from 'react-router-dom'
import { Layout } from 'antd'
import { AppProvider } from './contexts/AppContext'
import MainLayout from './components/MainLayout'
import LoginPage from './pages/LoginPage'
import ProductListPage from './pages/ProductListPage'
import ProductDetailPage from './pages/ProductDetailPage'
import CreateProductPage from './pages/CreateProductPage'
import BuyerOrdersPage from './pages/BuyerOrdersPage'
import SellerOrdersPage from './pages/SellerOrdersPage'
import OrderDetailPage from './pages/OrderDetailPage'
import DisputeManagePage from './pages/DisputeManagePage'
import UserFlowsPage from './pages/UserFlowsPage'
import { useApp } from './contexts/AppContext'

const { Content } = Layout

const ProtectedRoute = ({ children }) => {
  const { currentUser } = useApp()
  if (!currentUser) {
    return <Navigate to="/login" />
  }
  return children
}

const AppContent = () => {
  const { currentUser } = useApp()
  
  if (!currentUser) {
    return (
      <Routes>
        <Route path="/login" element={<LoginPage />} />
        <Route path="*" element={<Navigate to="/login" />} />
      </Routes>
    )
  }

  return (
    <MainLayout>
      <Content className="site-layout-content">
        <Routes>
          <Route path="/" element={<ProductListPage />} />
          <Route path="/products" element={<ProductListPage />} />
          <Route path="/products/:id" element={<ProductDetailPage />} />
          <Route path="/create-product" element={<CreateProductPage />} />
          <Route path="/buyer-orders" element={<BuyerOrdersPage />} />
          <Route path="/seller-orders" element={<SellerOrdersPage />} />
          <Route path="/orders/:id" element={<OrderDetailPage />} />
          <Route path="/disputes" element={<DisputeManagePage />} />
          <Route path="/flows" element={<UserFlowsPage />} />
          <Route path="/login" element={<Navigate to="/" />} />
          <Route path="*" element={<Navigate to="/" />} />
        </Routes>
      </Content>
    </MainLayout>
  )
}

function App() {
  return (
    <AppProvider>
      <AppContent />
    </AppProvider>
  )
}

export default App