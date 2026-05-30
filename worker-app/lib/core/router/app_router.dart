import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../../app.dart';
import '../../features/auth/presentation/screens/registration_screen.dart';
import '../../features/auth/presentation/screens/pending_approval_screen.dart';
import '../../features/auth/presentation/screens/login_screen.dart';
import '../../features/auth/presentation/screens/otp_screen.dart';
import '../../features/home/presentation/screens/home_screen.dart';
import '../../features/availability/presentation/screens/auto_offlined_screen.dart';
import '../../features/requests/data/models/incoming_request_model.dart';
import '../../features/requests/presentation/screens/incoming_request_screen.dart';
import '../../features/active_order/presentation/screens/active_order_screen.dart';
import '../../features/active_order/presentation/screens/evidence_upload_screen.dart';
import '../../features/chat/presentation/screens/chat_screen.dart';
import '../../features/earnings/presentation/screens/earnings_screen.dart';
import '../../features/orders/presentation/screens/order_history_screen.dart';
import '../../features/profile/presentation/screens/profile_screen.dart';
import '../../features/reviews/presentation/screens/rate_client_screen.dart';

// Stub pages for routes not yet implemented
class _StubPage extends StatelessWidget {
  final String title;
  const _StubPage(this.title);
  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: Text(title)),
    body: Center(child: Text('$title — coming soon', style: const TextStyle(color: Colors.grey))),
  );
}

final routerProvider = Provider<GoRouter>((ref) => GoRouter(
  initialLocation: '/login',
  routes: [
    GoRoute(path: '/register', builder: (_, __) => const RegistrationScreen()),
    GoRoute(path: '/login', builder: (_, __) => const LoginScreen()),
    GoRoute(path: '/pending', builder: (_, __) => const PendingApprovalScreen()),
    GoRoute(
      path: '/otp',
      builder: (_, state) => OtpScreen(phone: state.extra as String),
    ),
    ShellRoute(
      builder: (context, state, child) => WorkerScaffold(child: child),
      routes: [
        GoRoute(path: '/home', builder: (_, __) => const HomeScreen()),
        GoRoute(path: '/order-history', builder: (_, __) => const OrderHistoryScreen()),
        GoRoute(path: '/earnings', builder: (_, __) => const EarningsScreen()),
        GoRoute(path: '/profile', builder: (_, __) => const ProfileScreen()),
      ],
    ),
    GoRoute(
      path: '/incoming-request',
      builder: (_, state) {
        final request = state.extra as IncomingRequestModel?;
        if (request == null) return const _StubPage('Incoming Request');
        return IncomingRequestScreen(request: request);
      },
    ),
    GoRoute(
      path: '/active-order/:id',
      builder: (_, state) => ActiveOrderScreen(orderId: state.pathParameters['id']!),
    ),
    GoRoute(
      path: '/evidence-upload/:id',
      builder: (_, state) => EvidenceUploadScreen(orderId: state.pathParameters['id']!),
    ),
    GoRoute(
      path: '/chat/order/:id',
      builder: (_, state) => ChatScreen(
        title: 'Order Chat',
        subtitle: 'Order #${state.pathParameters['id']}',
      ),
    ),
    GoRoute(
      path: '/chat/admin',
      builder: (_, __) => const ChatScreen(title: 'Admin Support'),
    ),
    GoRoute(
      path: '/rate-client/:orderId',
      builder: (_, state) => RateClientScreen(orderId: state.pathParameters['orderId']!),
    ),
    GoRoute(
      path: '/auto-offlined',
      builder: (_, __) => const AutoOfflinedScreen(),
    ),
  ],
));
