import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:intl/intl.dart';
import '../../data/service_repository.dart';
import '../../data/models/service_model.dart';
import '../../../../core/theme/app_theme.dart';

final selectedServiceProvider = StateProvider<ServiceModel?>((ref) => null);
final selectedAddonsProvider = StateProvider<Set<String>>((ref) => {});

final servicesProvider = FutureProvider(
    (ref) => ref.watch(serviceRepositoryProvider).getServices());

final orderTotalProvider = Provider<double>((ref) {
  final service = ref.watch(selectedServiceProvider);
  final addons = ref.watch(selectedAddonsProvider);
  final allServices = ref.watch(servicesProvider).value ?? [];
  double total = service?.price ?? 0;
  for (final id in addons) {
    final addon = allServices.firstWhere(
        (s) => s.id == id,
        orElse: () => const ServiceModel(id: '', name: '', description: '',
            type: ServiceType.addon, price: 0, currency: 'AMD', durationMinutes: 0, isActive: true));
    total += addon.price;
  }
  return total;
});

class ServiceSelectionScreen extends ConsumerWidget {
  const ServiceSelectionScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final servicesAsync = ref.watch(servicesProvider);
    final selectedService = ref.watch(selectedServiceProvider);
    final selectedAddons = ref.watch(selectedAddonsProvider);
    final total = ref.watch(orderTotalProvider);
    final fmt = NumberFormat('#,##0', 'en_US');

    return Scaffold(
      appBar: AppBar(title: const Text('Choose Service')),
      body: servicesAsync.when(
        data: (services) {
          final mainServices = services.where((s) => s.type != ServiceType.addon).toList();
          final addons = services.where((s) => s.type == ServiceType.addon).toList();
          return Column(
            children: [
              Expanded(
                child: ListView(
                  padding: const EdgeInsets.all(16),
                  children: [
                    const Text('Services', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 16)),
                    const SizedBox(height: 8),
                    ...mainServices.map((s) => _ServiceCard(
                      service: s,
                      isSelected: selectedService?.id == s.id,
                      onTap: () => ref.read(selectedServiceProvider.notifier).state = s,
                    )),
                    if (addons.isNotEmpty) ...[
                      const SizedBox(height: 16),
                      const Text('Add-ons', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 16)),
                      const SizedBox(height: 8),
                      ...addons.map((a) => CheckboxListTile(
                        title: Text(a.name),
                        subtitle: Text('${fmt.format(a.price)} AMD'),
                        value: selectedAddons.contains(a.id),
                        onChanged: (v) {
                          final current = Set<String>.from(selectedAddons);
                          v! ? current.add(a.id) : current.remove(a.id);
                          ref.read(selectedAddonsProvider.notifier).state = current;
                        },
                      )),
                    ],
                  ],
                ),
              ),
              Container(
                padding: const EdgeInsets.all(16),
                decoration: const BoxDecoration(color: Colors.white,
                    boxShadow: [BoxShadow(color: Colors.black12, blurRadius: 8, offset: Offset(0, -2))]),
                child: Column(
                  children: [
                    Row(
                      mainAxisAlignment: MainAxisAlignment.spaceBetween,
                      children: [
                        const Text('Total', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 18)),
                        Text('${fmt.format(total)} AMD',
                            style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 18, color: AppTheme.primary)),
                      ],
                    ),
                    const SizedBox(height: 12),
                    ElevatedButton(
                      onPressed: selectedService == null ? null : () => context.push('/assignment-mode'),
                      child: const Text('Continue'),
                    ),
                  ],
                ),
              ),
            ],
          );
        },
        loading: () => const Center(child: CircularProgressIndicator()),
        error: (e, _) => Center(child: Text('Error: $e')),
      ),
    );
  }
}

class _ServiceCard extends StatelessWidget {
  final ServiceModel service;
  final bool isSelected;
  final VoidCallback onTap;
  const _ServiceCard({required this.service, required this.isSelected, required this.onTap});

  @override
  Widget build(BuildContext context) {
    final fmt = NumberFormat('#,##0', 'en_US');
    return Card(
      margin: const EdgeInsets.only(bottom: 8),
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(12),
        side: BorderSide(color: isSelected ? AppTheme.primary : Colors.transparent, width: 2),
      ),
      child: InkWell(
        onTap: onTap,
        borderRadius: BorderRadius.circular(12),
        child: Padding(
          padding: const EdgeInsets.all(16),
          child: Row(
            children: [
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(service.name, style: const TextStyle(fontWeight: FontWeight.bold)),
                    Text(service.description, style: TextStyle(color: Colors.grey.shade600, fontSize: 13)),
                    Text('~${service.durationMinutes} min',
                        style: TextStyle(color: Colors.grey.shade500, fontSize: 12)),
                  ],
                ),
              ),
              Text('${fmt.format(service.price)} AMD',
                  style: const TextStyle(fontWeight: FontWeight.w600, color: AppTheme.primary)),
            ],
          ),
        ),
      ),
    );
  }
}
