import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../../../auth/presentation/providers/auth_provider.dart';
import '../../../../core/theme/app_theme.dart';

class ProfileScreen extends ConsumerWidget {
  const ProfileScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) => Scaffold(
    appBar: AppBar(title: const Text('Profile')),
    body: ListView(
      children: [
        const SizedBox(height: 24),
        Center(
          child: Column(
            children: [
              CircleAvatar(
                radius: 40, backgroundColor: AppTheme.primary,
                child: const Text('AP', style: TextStyle(fontSize: 24, color: Colors.white, fontWeight: FontWeight.bold)),
              ),
              const SizedBox(height: 12),
              const Text('Ani Petrosyan', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 18)),
              const Text('+374 77 123 456', style: TextStyle(color: Colors.grey)),
            ],
          ),
        ),
        const SizedBox(height: 24),
        const Divider(),
        ListTile(
          leading: const Icon(Icons.location_on_outlined),
          title: const Text('Saved Addresses'),
          trailing: const Icon(Icons.chevron_right),
          onTap: () {},
        ),
        ListTile(
          leading: const Icon(Icons.payment_outlined),
          title: const Text('Payment Methods'),
          trailing: const Icon(Icons.chevron_right),
          onTap: () {},
        ),
        ListTile(
          leading: const Icon(Icons.support_agent_outlined),
          title: const Text('Contact Support'),
          trailing: const Icon(Icons.chevron_right),
          onTap: () => context.push('/support-chat'),
        ),
        const Divider(),
        ListTile(
          leading: const Icon(Icons.logout, color: AppTheme.error),
          title: const Text('Sign Out', style: TextStyle(color: AppTheme.error)),
          onTap: () async {
            await ref.read(authNotifierProvider.notifier).signOut();
            if (context.mounted) context.go('/login');
          },
        ),
      ],
    ),
  );
}
