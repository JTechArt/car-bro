import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../../features/auth/presentation/screens/onboarding_screen.dart';
import '../../features/auth/presentation/screens/login_screen.dart';
import '../../features/auth/presentation/screens/otp_screen.dart';
import '../../features/auth/presentation/providers/auth_provider.dart';
import '../../features/home/presentation/screens/home_screen.dart';
import '../../features/services/presentation/screens/service_selection_screen.dart';
import '../../features/assignment/presentation/screens/assignment_mode_screen.dart';
import '../../features/assignment/presentation/screens/auto_assign_screen.dart';
import '../../features/assignment/presentation/screens/broadcast_screen.dart';
import '../../features/assignment/presentation/screens/client_pick_screen.dart';
import '../../features/orders/presentation/screens/order_tracking_screen.dart';
import '../../features/orders/presentation/screens/order_complete_screen.dart';
import '../../features/orders/presentation/screens/order_history_screen.dart';
import '../../features/chat/presentation/screens/chat_screen.dart';
import '../../features/chat/presentation/screens/support_chat_screen.dart';
import '../../features/reviews/presentation/screens/review_screen.dart';
import '../../features/reviews/presentation/screens/dispute_screen.dart';
import '../../features/notifications/presentation/screens/notifications_screen.dart';
import '../../features/profile/presentation/screens/profile_screen.dart';

// Stub page for routes not yet implemented
class _StubPage extends StatelessWidget {
  final String title;
  const _StubPage(this.title);
  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: Text(title)),
    body: Center(child: Text('$title — coming soon', style: const TextStyle(color: Colors.grey))),
  );
}

final routerProvider = Provider<GoRouter>((ref) {
  return GoRouter(
    initialLocation: '/onboarding',
    redirect: (context, state) async {
      final authStatus = await ref.read(authStatusProvider.future);
      final isAuth = authStatus == AuthStatus.authenticated;
      final isAuthRoute = state.matchedLocation.startsWith('/onboarding') ||
          state.matchedLocation.startsWith('/login') ||
          state.matchedLocation.startsWith('/otp');
      if (isAuth && isAuthRoute) return '/home';
      return null;
    },
    routes: [
      GoRoute(path: '/onboarding', builder: (_, __) => const OnboardingScreen()),
      GoRoute(path: '/login', builder: (_, __) => const LoginScreen()),
      GoRoute(path: '/otp', builder: (_, state) => OtpScreen(phone: state.extra as String)),
      ShellRoute(
        builder: (context, state, child) => _MainScaffold(child: child),
        routes: [
          GoRoute(path: '/home', builder: (_, __) => const HomeScreen()),
          GoRoute(path: '/orders', builder: (_, __) => const OrderHistoryScreen()),
          GoRoute(path: '/notifications', builder: (_, __) => const NotificationsScreen()),
          GoRoute(path: '/profile', builder: (_, __) => const ProfileScreen()),
        ],
      ),
      GoRoute(path: '/services', builder: (_, __) => const ServiceSelectionScreen()),
      GoRoute(path: '/assignment-mode', builder: (_, __) => const AssignmentModeScreen()),
      GoRoute(path: '/auto-assign', builder: (_, __) => const AutoAssignScreen()),
      GoRoute(path: '/broadcast', builder: (_, __) => const BroadcastScreen()),
      GoRoute(path: '/client-pick', builder: (_, __) => const ClientPickScreen()),
      GoRoute(path: '/order-tracking/:id', builder: (_, state) => OrderTrackingScreen(orderId: state.pathParameters['id']!)),
      GoRoute(path: '/chat/:id', builder: (_, state) => ChatScreen(chatId: state.pathParameters['id']!, otherPartyName: 'Armen K.', otherPartyPhone: '+37491234567')),
      GoRoute(path: '/support-chat', builder: (_, __) => const SupportChatScreen()),
      GoRoute(path: '/order-complete/:id', builder: (_, state) => OrderCompleteScreen(orderId: state.pathParameters['id']!)),
      GoRoute(path: '/review/:id', builder: (_, state) => ReviewScreen(orderId: state.pathParameters['id']!, washerName: (state.extra as String?) ?? 'Washer')),
      GoRoute(path: '/dispute/:id', builder: (_, state) => DisputeScreen(orderId: state.pathParameters['id']!)),
      GoRoute(path: '/orders/:id', builder: (_, __) => const _StubPage('Order Detail')),
    ],
  );
});

class _MainScaffold extends ConsumerWidget {
  final Widget child;
  const _MainScaffold({required this.child});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final location = GoRouterState.of(context).matchedLocation;
    return Scaffold(
      body: child,
      bottomNavigationBar: NavigationBar(
        selectedIndex: _indexFromLocation(location),
        onDestinationSelected: (i) {
          switch (i) {
            case 0: context.go('/home');
            case 1: context.go('/orders');
            case 2: context.go('/notifications');
            case 3: context.go('/profile');
          }
        },
        destinations: const [
          NavigationDestination(icon: Icon(Icons.map_outlined), label: 'Home'),
          NavigationDestination(icon: Icon(Icons.receipt_outlined), label: 'Orders'),
          NavigationDestination(icon: Icon(Icons.notifications_outlined), label: 'Alerts'),
          NavigationDestination(icon: Icon(Icons.person_outline), label: 'Profile'),
        ],
      ),
    );
  }

  int _indexFromLocation(String location) {
    if (location.startsWith('/home')) return 0;
    if (location.startsWith('/orders')) return 1;
    if (location.startsWith('/notifications')) return 2;
    if (location.startsWith('/profile')) return 3;
    return 0;
  }
}
