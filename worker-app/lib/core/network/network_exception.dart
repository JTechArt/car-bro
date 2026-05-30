class NetworkException implements Exception {
  final String message;
  final int? statusCode;

  const NetworkException(this.message, {this.statusCode});

  factory NetworkException.fromResponse(int statusCode, dynamic data) {
    final message = data is Map ? (data['message'] ?? data['error'] ?? 'Request failed') : 'Request failed';
    return NetworkException(message.toString(), statusCode: statusCode);
  }

  @override
  String toString() => 'NetworkException: $message (status: $statusCode)';
}
