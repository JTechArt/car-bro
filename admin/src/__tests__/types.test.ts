import { describe, it, expectTypeOf } from 'vitest';
import type {
  Admin, Worker, WorkerStatus, Order, OrderStatus, AssignmentMode,
  Service, ServiceType, Dispute, DisputeReason, DisputeStatus,
  Chat, Message, SystemConfig, Promo, DashboardStats,
  RevenueData, OrderStats, AssignmentModeStats, TopWorker
} from '../types';

describe('Shared Types', () => {
  it('WorkerStatus enum has required values', () => {
    const status: WorkerStatus = 'ACTIVE';
    expectTypeOf(status).toBeString();
  });
  it('OrderStatus enum has required values', () => {
    const status: OrderStatus = 'COMPLETED';
    expectTypeOf(status).toBeString();
  });
  it('DisputeStatus enum has required values', () => {
    const status: DisputeStatus = 'OPEN';
    expectTypeOf(status).toBeString();
  });
  it('Admin type has required fields', () => {
    const admin: Admin = { id: '1', email: 'admin@carbro.am', name: 'Admin' };
    expectTypeOf(admin.id).toBeString();
  });
  it('DashboardStats type has required fields', () => {
    const stats: DashboardStats = {
      activeOrders: 0, onlineWorkers: 0, todayRevenue: 0,
      completedToday: 0, cancelledToday: 0, openDisputes: 0,
      pendingApprovals: 0, autoOfflinedWorkers: 0,
    };
    expectTypeOf(stats.activeOrders).toBeNumber();
  });
});
