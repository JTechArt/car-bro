class IncomingRequestModel {
  final String orderId;
  final String serviceName;
  final double orderValueAmd;
  final double clientRatingAverage;
  final int clientRatingCount;
  final double distanceKm;
  final int etaMinutes;
  final double clientLat;
  final double clientLng;
  final String clientAddress;

  const IncomingRequestModel({
    required this.orderId,
    required this.serviceName,
    required this.orderValueAmd,
    required this.clientRatingAverage,
    required this.clientRatingCount,
    required this.distanceKm,
    required this.etaMinutes,
    required this.clientLat,
    required this.clientLng,
    required this.clientAddress,
  });

  factory IncomingRequestModel.fromJson(Map<String, dynamic> json) =>
      IncomingRequestModel(
        orderId: json['orderId'] as String,
        serviceName: json['serviceName'] as String,
        orderValueAmd: (json['orderValueAmd'] as num).toDouble(),
        clientRatingAverage: (json['clientRatingAverage'] as num).toDouble(),
        clientRatingCount: json['clientRatingCount'] as int,
        distanceKm: (json['distanceKm'] as num).toDouble(),
        etaMinutes: json['etaMinutes'] as int,
        clientLat: (json['clientLat'] as num).toDouble(),
        clientLng: (json['clientLng'] as num).toDouble(),
        clientAddress: json['clientAddress'] as String,
      );
}
