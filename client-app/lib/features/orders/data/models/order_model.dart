// lib/features/orders/data/models/order_model.dart
enum OrderStatus { pending, assigned, enRoute, inProgress, completed, cancelled, disputed }

class OrderModel {
  final String id;
  final String clientId;
  final String? workerId;
  final OrderStatus status;
  final double latitude;
  final double longitude;
  final String address;
  final double totalPrice;
  final List<String> completionEvidenceUrls;

  const OrderModel({
    required this.id, required this.clientId, this.workerId,
    required this.status, required this.latitude, required this.longitude,
    required this.address, required this.totalPrice,
    this.completionEvidenceUrls = const [],
  });

  factory OrderModel.fromJson(Map<String, dynamic> json) {
    final statusMap = {
      'PENDING': OrderStatus.pending, 'ASSIGNED': OrderStatus.assigned,
      'EN_ROUTE': OrderStatus.enRoute, 'IN_PROGRESS': OrderStatus.inProgress,
      'COMPLETED': OrderStatus.completed, 'CANCELLED': OrderStatus.cancelled,
      'DISPUTED': OrderStatus.disputed,
    };
    final loc = json['location'] as Map<String, dynamic>? ?? {};
    return OrderModel(
      id: json['id'] as String,
      clientId: json['clientId'] as String,
      workerId: json['workerId'] as String?,
      status: statusMap[json['status']] ?? OrderStatus.pending,
      latitude: (loc['latitude'] as num?)?.toDouble() ?? 0,
      longitude: (loc['longitude'] as num?)?.toDouble() ?? 0,
      address: loc['address'] as String? ?? '',
      totalPrice: (json['totalPrice'] as num?)?.toDouble() ?? 0,
      completionEvidenceUrls: (json['completionEvidenceUrls'] as List?)?.map((e) => e as String).toList() ?? [],
    );
  }
}
