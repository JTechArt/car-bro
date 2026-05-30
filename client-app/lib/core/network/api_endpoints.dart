class ApiEndpoints {
  static const String baseUrl = String.fromEnvironment('API_BASE_URL', defaultValue: 'http://localhost:8080');

  static const String sendOtp = '/api/auth/otp/send';
  static const String verifyOtp = '/api/auth/otp/verify';
  static const String refreshToken = '/api/auth/refresh';
  static const String workerNearby = '/api/workers/nearby';
  static const String orders = '/api/orders';
  static String orderById(String id) => '/api/orders/$id';
  static String orderStatus(String id) => '/api/orders/$id/status';
  static String orderCancel(String id) => '/api/orders/$id/cancel';
  static String orderEvidenceUrl(String id) => '/api/orders/$id/evidence/upload-url';
  static String orderEvidence(String id) => '/api/orders/$id/evidence';
  static const String services = '/api/services';
  static const String reviews = '/api/reviews';
  static String workerReviews(String id) => '/api/reviews/worker/$id';
  static const String disputes = '/api/disputes';
  static const String paymentMethods = '/api/payments/methods';
  static const String applyPromo = '/api/orders/apply-promo';
  static String orderChat(String orderId) => '/api/chats/order/$orderId';
  static String orderChatMessages(String orderId) => '/api/chats/order/$orderId/messages';
  static const String supportChat = '/api/chats/support';
  static const String supportChatMessages = '/api/chats/support/messages';
  static const String notifications = '/api/notifications';
  static String markNotificationRead(String id) => '/api/notifications/$id/read';
  static const String markAllNotificationsRead = '/api/notifications/read-all';
}
