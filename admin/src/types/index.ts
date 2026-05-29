export type WorkerStatus = 'ACTIVE' | 'SUSPENDED' | 'PENDING_APPROVAL' | 'REJECTED' | 'OFFLINE';
export type OrderStatus = 'PLACED' | 'ASSIGNED' | 'EN_ROUTE' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED' | 'DISPUTED';
export type AssignmentMode = 'AUTO' | 'BROADCAST' | 'PICK';
export type ServiceType = 'FIXED' | 'TIER' | 'ADDON';
export type DisputeReason = 'QUALITY' | 'NO_SHOW' | 'DAMAGE' | 'OVERCHARGE' | 'OTHER';
export type DisputeStatus = 'OPEN' | 'ESCALATED' | 'RESOLVED';
export type PayoutStatus = 'PENDING' | 'PROCESSED';
export type PromoDiscountType = 'PERCENT' | 'FIXED';
export type PromoStatus = 'ACTIVE' | 'EXPIRED' | 'EXHAUSTED';

export interface Admin { id: string; email: string; name: string; }
export interface Worker { id: string; name: string; phone: string; status: WorkerStatus; rating: number; jobsCompleted: number; strikes: number; joinedAt: string; equipment?: string; idPhotoUrl?: string; latitude?: number; longitude?: number; }
export interface Client { id: string; name: string; phone: string; ordersCount: number; rating: number; disputesFiled: number; joinedAt: string; status: 'ACTIVE' | 'SUSPENDED'; }
export interface Service { id: string; name: string; description?: string; type: ServiceType; price: number; durationMinutes: number; displayOrder: number; active: boolean; }
export interface OrderTimelineStep { step: string; timestamp: string; label: string; }
export interface Order { id: string; clientId?: string; clientName: string; workerId?: string; workerName: string; service: string; status: OrderStatus; amount: number; assignmentMode: AssignmentMode; createdAt: string; timeline: OrderTimelineStep[]; evidence: string[]; paymentRef?: string; reviewId?: string; disputeId?: string; }
export interface Payment { id: string; orderId: string; amount: number; status: 'PENDING' | 'COMPLETED' | 'REFUNDED'; gatewayRef: string; createdAt: string; }
export interface Review { id: string; orderId: string; fromId: string; toId: string; rating: number; comment?: string; createdAt: string; }
export interface Dispute { id: string; orderId?: string; clientId?: string; clientName: string; workerId?: string; workerName: string; reason: DisputeReason; status: DisputeStatus; createdAt: string; evidence: string[]; adminNote?: string; resolvedAt?: string; resolvedBy?: string; }
export interface Chat { id: string; participantId: string; participantName: string; lastMessage: string; lastMessageAt: string; unreadCount: number; }
export interface Message { id: string; chatId: string; senderId: string; senderName: string; body: string; sentAt: string; isAdmin: boolean; }
export interface SystemConfig { key: string; value: string; description: string; }
export interface Promo { id: string; code: string; discountType: PromoDiscountType; value: number; maxUses: number; usedCount: number; expiresAt: string; status: PromoStatus; active: boolean; }
export interface Payout { id: string; workerId: string; workerName: string; period: string; ordersCount: number; totalEarned: number; payoutAmount: number; status: PayoutStatus; }
export interface DashboardStats { activeOrders: number; onlineWorkers: number; todayRevenue: number; completedToday: number; cancelledToday: number; openDisputes: number; pendingApprovals: number; autoOfflinedWorkers: number; }
export interface RevenueData { date: string; revenue: number; }
export interface OrderStats { completed: number; cancelled: number; disputed: number; }
export interface AssignmentModeStats { AUTO: number; BROADCAST: number; PICK: number; }
export interface TopWorker { id: string; name: string; jobsCompleted: number; rating: number; earnings: number; }
export interface BadgeCounts { openDisputes: number; unreadSupportMessages: number; unreadWorkerMessages: number; }
export interface PaginatedResponse<T> { data: T[]; total: number; page?: number; pageSize?: number; }
