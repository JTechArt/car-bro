import { http, HttpResponse } from 'msw';

export const handlers = [
  http.post('/api/auth/admin/login', () =>
    HttpResponse.json({ token: 'mock-jwt-token', admin: { id: '1', email: 'admin@carbro.am', name: 'Admin User' } })
  ),
  http.get('/api/dashboard/stats', () =>
    HttpResponse.json({ activeOrders: 12, onlineWorkers: 8, todayRevenue: 145000, completedToday: 23, cancelledToday: 2, openDisputes: 3, pendingApprovals: 5, autoOfflinedWorkers: 1 })
  ),
  http.get('/api/dashboard/recent-orders', () => HttpResponse.json([])),
  http.get('/api/workers', () => HttpResponse.json({ data: [], total: 0 })),
  http.get('/api/workers/:id', ({ params }) =>
    HttpResponse.json({ id: params.id, name: 'Test Worker', phone: '+37491000000', status: 'ACTIVE', rating: 4.8, jobsCompleted: 100, strikes: 0, joinedAt: '2024-01-01T00:00:00Z' })
  ),
  http.get('/api/orders', () => HttpResponse.json({ data: [], total: 0 })),
  http.get('/api/orders/:id', ({ params }) =>
    HttpResponse.json({ id: params.id, clientName: 'Test Client', workerName: 'Test Worker', service: 'Basic Wash', status: 'COMPLETED', amount: 5000, assignmentMode: 'AUTO', createdAt: '2024-01-01T00:00:00Z', timeline: [{ step: 'PLACED', label: 'Order Placed', timestamp: '2024-01-01T10:00:00Z' }], evidence: [] })
  ),
  http.get('/api/disputes', () => HttpResponse.json({ data: [], total: 0 })),
  http.get('/api/disputes/:id', ({ params }) =>
    HttpResponse.json({ id: params.id, clientName: 'Test Client', workerName: 'Test Worker', reason: 'QUALITY', status: 'OPEN', createdAt: '2024-01-01T00:00:00Z', evidence: [], adminNote: '' })
  ),
  http.get('/api/clients', () => HttpResponse.json({ data: [], total: 0 })),
  http.get('/api/services', () => HttpResponse.json([])),
  http.get('/api/payouts', () => HttpResponse.json([])),
  http.get('/api/promos', () => HttpResponse.json([])),
  http.get('/api/analytics/revenue', () => HttpResponse.json([])),
  http.get('/api/analytics/order-stats', () => HttpResponse.json({ completed: 0, cancelled: 0, disputed: 0 })),
  http.get('/api/analytics/assignment-modes', () => HttpResponse.json({ AUTO: 0, BROADCAST: 0, PICK: 0 })),
  http.get('/api/analytics/top-workers', () => HttpResponse.json([])),
  http.get('/api/config', () => HttpResponse.json([
    { key: 'auto_offline_threshold', value: '2', description: 'Missed requests before auto-offline' },
    { key: 'broadcast_radius_km', value: '5', description: 'Default broadcast radius' },
    { key: 'dispute_window_hours', value: '48', description: 'Hours to dispute' },
    { key: 'payout_percentage', value: '80', description: 'Payout %' },
    { key: 'review_window_hours', value: '24', description: 'Review window' },
    { key: 'strike_threshold', value: '3', description: 'Strike threshold' },
  ])),
  http.get('/api/chat/support', () => HttpResponse.json([])),
  http.get('/api/chat/workers', () => HttpResponse.json([])),
  http.get('/api/badges', () => HttpResponse.json({ openDisputes: 0, unreadSupportMessages: 0, unreadWorkerMessages: 0 })),
  http.patch('/api/admin/workers/:id/approve', ({ params }) =>
    HttpResponse.json({ id: params.id, name: 'Test Worker', phone: '+37491000000', status: 'ACTIVE', rating: 0, jobsCompleted: 0, strikes: 0, joinedAt: '2024-01-01T00:00:00Z' })
  ),
  http.patch('/api/admin/workers/:id/reject', ({ params }) =>
    HttpResponse.json({ id: params.id, status: 'REJECTED' })
  ),
  http.patch('/api/admin/workers/:id/suspend', ({ params }) =>
    HttpResponse.json({ id: params.id, status: 'SUSPENDED' })
  ),
  http.patch('/api/admin/workers/:id/reactivate', ({ params }) =>
    HttpResponse.json({ id: params.id, status: 'ACTIVE' })
  ),
  http.patch('/api/admin/workers/:id/clear-strikes', ({ params }) =>
    HttpResponse.json({ id: params.id, strikes: 0 })
  ),
  http.patch('/api/admin/workers/:id', ({ params }) =>
    HttpResponse.json({ id: params.id, equipment: 'Updated equipment' })
  ),
  http.patch('/api/admin/orders/:id/reassign', () => HttpResponse.json({ status: 'ASSIGNED' })),
  http.patch('/api/admin/orders/:id/force-cancel', () => HttpResponse.json({ status: 'CANCELLED' })),
  http.post('/api/admin/orders/:id/refund', () => HttpResponse.json({ status: 'REFUNDED' })),
  http.patch('/api/admin/disputes/:id/resolve', () => HttpResponse.json({ id: 'd1', status: 'RESOLVED' })),
  http.get('/api/clients/:id', ({ params }) => HttpResponse.json({ id: params.id, name: 'Test Client', phone: '+37477000001', ordersCount: 5, rating: 4.6, disputesFiled: 0, joinedAt: '2024-01-01T00:00:00Z', status: 'ACTIVE' })),
  http.patch('/api/admin/clients/:id/suspend', ({ params }) => HttpResponse.json({ id: params.id, status: 'SUSPENDED' })),
  http.patch('/api/admin/clients/:id/reactivate', ({ params }) => HttpResponse.json({ id: params.id, status: 'ACTIVE' })),
  http.get('/api/chat/:chatId/messages', () => HttpResponse.json([])),
  http.post('/api/chat/support/:chatId/messages', () => HttpResponse.json({ id: 'msg1', chatId: 'c1', senderId: 'admin', senderName: 'Admin', body: 'Hello', sentAt: new Date().toISOString(), isAdmin: true })),
  http.post('/api/chat/workers/:chatId/messages', () => HttpResponse.json({ id: 'msg1', chatId: 'c1', senderId: 'admin', senderName: 'Admin', body: 'Hello', sentAt: new Date().toISOString(), isAdmin: true })),
  http.patch('/api/admin/services/:id', ({ params }) => HttpResponse.json({ id: params.id, active: true })),
  http.post('/api/admin/services', () => HttpResponse.json({ id: 'svc-new', name: 'New Service', type: 'FIXED', price: 3000, durationMinutes: 30, displayOrder: 1, active: true })),
  http.post('/api/admin/payouts/process', () => HttpResponse.json({ processed: true })),
  http.post('/api/admin/promos', () => HttpResponse.json({ id: 'promo-new', code: 'TEST10', discountType: 'PERCENT', value: 10, maxUses: 100, usedCount: 0, expiresAt: '2025-12-31T00:00:00Z', status: 'ACTIVE', active: true })),
  http.delete('/api/admin/promos/:id', () => HttpResponse.json({ id: 'promo-1', active: false })),
  http.put('/api/admin/config/:key', ({ params }) => HttpResponse.json({ key: params.key, value: '3', description: 'Updated' })),
];
