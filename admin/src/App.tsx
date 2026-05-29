import { Routes, Route, Navigate } from 'react-router-dom';
import { AppLayout } from '@/components/layout/AppLayout';
import { ProtectedRoute } from '@/routes/ProtectedRoute';
import { LoginPage } from '@/features/auth/pages/LoginPage';
import { lazy, Suspense } from 'react';
import { Spinner } from '@/components/ui/Spinner';

const DashboardPage = lazy(() => import('@/features/dashboard/pages/DashboardPage').then(m => ({ default: m.DashboardPage })));
// Lazy placeholders for all other pages (will be created in subsequent tasks)
const AllWashersPage = lazy(() => import('@/features/washers/pages/AllWashersPage').then(m => ({ default: m.AllWashersPage })));
const ApprovalQueuePage = lazy(() => import('@/features/washers/pages/ApprovalQueuePage').then(m => ({ default: m.ApprovalQueuePage })));
const WasherDetailPage = lazy(() => import('@/features/washers/pages/WasherDetailPage').then(m => ({ default: m.WasherDetailPage })));
const OrdersPage = lazy(() => import('@/features/orders/pages/OrdersPage').then(m => ({ default: m.OrdersPage })));
const OrderDetailPage = lazy(() => import('@/features/orders/pages/OrderDetailPage').then(m => ({ default: m.OrderDetailPage })));
const DisputesPage = lazy(() => import('@/features/disputes/pages/DisputesPage').then(m => ({ default: m.DisputesPage })));
const DisputeDetailPage = lazy(() => import('@/features/disputes/pages/DisputeDetailPage').then(m => ({ default: m.DisputeDetailPage })));
const ClientsPage = lazy(() => import('@/features/clients/pages/ClientsPage').then(m => ({ default: m.ClientsPage })));
const ClientDetailPage = lazy(() => import('@/features/clients/pages/ClientDetailPage').then(m => ({ default: m.ClientDetailPage })));
const SupportChatPage = lazy(() => import('@/features/chat/pages/SupportChatPage').then(m => ({ default: m.SupportChatPage })));
const WorkerChatsPage = lazy(() => import('@/features/chat/pages/WorkerChatsPage').then(m => ({ default: m.WorkerChatsPage })));
const ServicesPage = lazy(() => import('@/features/services/pages/ServicesPage').then(m => ({ default: m.ServicesPage })));
const PayoutsPage = lazy(() => import('@/features/payouts/pages/PayoutsPage').then(m => ({ default: m.PayoutsPage })));
const PromosPage = lazy(() => import('@/features/promos/pages/PromosPage').then(m => ({ default: m.PromosPage })));
const AnalyticsPage = lazy(() => import('@/features/analytics/pages/AnalyticsPage').then(m => ({ default: m.AnalyticsPage })));
const SystemConfigPage = lazy(() => import('@/features/config/pages/SystemConfigPage').then(m => ({ default: m.SystemConfigPage })));

function PageLoader() { return <div className="flex items-center justify-center h-64"><Spinner size="lg" /></div>; }

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route element={<ProtectedRoute><AppLayout /></ProtectedRoute>}>
        <Route index element={<Navigate to="/dashboard" replace />} />
        <Route path="/dashboard" element={<Suspense fallback={<PageLoader />}><DashboardPage /></Suspense>} />
        <Route path="/washers" element={<Suspense fallback={<PageLoader />}><AllWashersPage /></Suspense>} />
        <Route path="/washers/approval" element={<Suspense fallback={<PageLoader />}><ApprovalQueuePage /></Suspense>} />
        <Route path="/washers/:id" element={<Suspense fallback={<PageLoader />}><WasherDetailPage /></Suspense>} />
        <Route path="/orders" element={<Suspense fallback={<PageLoader />}><OrdersPage /></Suspense>} />
        <Route path="/orders/:id" element={<Suspense fallback={<PageLoader />}><OrderDetailPage /></Suspense>} />
        <Route path="/disputes" element={<Suspense fallback={<PageLoader />}><DisputesPage /></Suspense>} />
        <Route path="/disputes/:id" element={<Suspense fallback={<PageLoader />}><DisputeDetailPage /></Suspense>} />
        <Route path="/clients" element={<Suspense fallback={<PageLoader />}><ClientsPage /></Suspense>} />
        <Route path="/clients/:id" element={<Suspense fallback={<PageLoader />}><ClientDetailPage /></Suspense>} />
        <Route path="/chat/support" element={<Suspense fallback={<PageLoader />}><SupportChatPage /></Suspense>} />
        <Route path="/chat/workers" element={<Suspense fallback={<PageLoader />}><WorkerChatsPage /></Suspense>} />
        <Route path="/services" element={<Suspense fallback={<PageLoader />}><ServicesPage /></Suspense>} />
        <Route path="/payouts" element={<Suspense fallback={<PageLoader />}><PayoutsPage /></Suspense>} />
        <Route path="/promos" element={<Suspense fallback={<PageLoader />}><PromosPage /></Suspense>} />
        <Route path="/analytics" element={<Suspense fallback={<PageLoader />}><AnalyticsPage /></Suspense>} />
        <Route path="/config" element={<Suspense fallback={<PageLoader />}><SystemConfigPage /></Suspense>} />
      </Route>
      <Route path="*" element={<Navigate to="/dashboard" replace />} />
    </Routes>
  );
}
