class ApiEndpoints {
  static const String baseUrl = String.fromEnvironment(
    'API_BASE_URL',
    defaultValue: 'http://localhost:8080',
  );

  static const String sendOtp = '/api/auth/otp/send';
  static const String verifyOtp = '/api/auth/otp/verify';
  static const String refreshToken = '/api/auth/refresh';
  static const String workerRegister = '/api/workers/register';
  static const String workerStatus = '/api/workers/me/status';
  static const String workerLocation = '/api/workers/me/location';
  static const String workerReactivate = '/api/workers/me/reactivate';
  static String orderStatus(String id) => '/api/orders/$id/status';
  static String orderCancel(String id) => '/api/orders/$id/cancel';
  static String orderEvidenceUploadUrl(String id) => '/api/orders/$id/evidence/upload-url';
  static String orderEvidence(String id) => '/api/orders/$id/evidence';
  static const String reviews = '/api/reviews';
  static String orderChatMessages(String orderId) => '/api/chats/order/$orderId/messages';
  static const String adminChat = '/api/chats/admin';
  static const String adminChatMessages = '/api/chats/admin/messages';
  static const String earnings = '/api/workers/me/earnings';
  static const String notifications = '/api/notifications';
}
