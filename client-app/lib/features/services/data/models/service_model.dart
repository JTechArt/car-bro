enum ServiceType { fixed, tier, addon }

class ServiceModel {
  final String id;
  final String name;
  final String description;
  final ServiceType type;
  final double price;
  final String currency;
  final int durationMinutes;
  final bool isActive;

  const ServiceModel({
    required this.id, required this.name, required this.description,
    required this.type, required this.price, required this.currency,
    required this.durationMinutes, required this.isActive,
  });

  factory ServiceModel.fromJson(Map<String, dynamic> json) => ServiceModel(
    id: json['id'] as String,
    name: json['name'] as String,
    description: json['description'] as String? ?? '',
    type: ServiceType.values.firstWhere(
        (e) => e.name.toUpperCase() == (json['type'] as String? ?? 'FIXED')),
    price: (json['price'] as num).toDouble(),
    currency: json['currency'] as String? ?? 'AMD',
    durationMinutes: json['durationMinutes'] as int? ?? 0,
    isActive: json['isActive'] as bool? ?? true,
  );
}
