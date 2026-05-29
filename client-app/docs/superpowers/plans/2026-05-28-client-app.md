# Car-Bro Client App Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the Car-bro Flutter client mobile app — the end-customer app for requesting on-demand car washes anywhere in Yerevan, Armenia.

**Architecture:** Flutter with Riverpod for state management, Repository pattern for the data layer, GoRouter for navigation. Feature-first folder structure. Each feature owns its data, domain, and presentation layers.

**Tech Stack:** Flutter 3.x, Dart, flutter_riverpod + riverpod_annotation, go_router, dio, web_socket_channel, google_maps_flutter, firebase_messaging, flutter_secure_storage, image_picker, url_launcher, connectivity_plus, intl (AMD formatting)

---

## Project Structure

```
client-app/
  lib/
    main.dart
    app.dart
    core/
      network/
        dio_client.dart
        api_endpoints.dart
        network_exception.dart
      storage/secure_storage.dart
      router/app_router.dart
      theme/app_theme.dart
      widgets/
        app_button.dart
        app_text_field.dart
        loading_overlay.dart
        error_snackbar.dart
    features/
      auth/
        data/
          auth_remote_data_source.dart
          auth_repository.dart
          models/token_pair_model.dart
        presentation/
          providers/auth_provider.dart
          screens/
            onboarding_screen.dart
            login_screen.dart
            otp_screen.dart
          widgets/
            otp_input_field.dart
      home/
        presentation/
          providers/home_provider.dart
          screens/home_screen.dart
          widgets/
            map_widget.dart
            nearby_badge.dart
      services/
        data/
          service_remote_data_source.dart
          service_repository.dart
          models/service_model.dart
        presentation/
          providers/service_provider.dart
          screens/service_selection_screen.dart
          widgets/
            service_card.dart
            addon_toggle.dart
            price_summary_bar.dart
            promo_field.dart
      assignment/
        presentation/
          providers/assignment_provider.dart
          screens/
            assignment_mode_screen.dart
            auto_assign_screen.dart
            broadcast_screen.dart
            client_pick_screen.dart
          widgets/
            washer_card.dart
            radius_slider.dart
      orders/
        data/
          order_remote_data_source.dart
          order_repository.dart
          order_websocket_service.dart
          models/
            order_model.dart
            order_status_model.dart
        presentation/
          providers/order_provider.dart
          screens/
            order_tracking_screen.dart
            order_complete_screen.dart
            order_history_screen.dart
            order_detail_screen.dart
          widgets/
            status_timeline.dart
            washer_location_map.dart
      chat/
        data/
          chat_remote_data_source.dart
          chat_repository.dart
          chat_websocket_service.dart
          models/message_model.dart
        presentation/
          providers/chat_provider.dart
          screens/chat_screen.dart
          widgets/
            message_bubble.dart
            chat_input.dart
      payment/
        data/
          payment_remote_data_source.dart
          payment_repository.dart
          models/payment_method_model.dart
        presentation/
          providers/payment_provider.dart
          screens/
            payment_methods_screen.dart
            checkout_screen.dart
      reviews/
        data/
          review_remote_data_source.dart
          review_repository.dart
        presentation/
          providers/review_provider.dart
          screens/
            review_screen.dart
            dispute_screen.dart
          widgets/star_rating_widget.dart
      notifications/
        data/
          notification_remote_data_source.dart
          notification_repository.dart
          models/notification_model.dart
        presentation/
          providers/notification_provider.dart
          screens/notifications_screen.dart
      profile/
        presentation/
          providers/profile_provider.dart
          screens/profile_screen.dart
  test/
    core/network/dio_client_test.dart
    features/
      auth/auth_repository_test.dart
      services/service_repository_test.dart
      orders/order_provider_test.dart
      chat/chat_provider_test.dart
      reviews/review_repository_test.dart
  pubspec.yaml
  analysis_options.yaml
```

---

## Task 1: Project Bootstrap

**Files:**
- Create: `pubspec.yaml`
- Create: `lib/main.dart`
- Create: `lib/core/theme/app_theme.dart`

- [ ] **Step 1: Create Flutter project**

```bash
flutter create client_app --org com.carbro --platforms ios,android
cd client_app
```

- [ ] **Step 2: Write pubspec.yaml**

```yaml
name: client_app
description: Car-bro client app
publish_to: none
version: 1.0.0+1

environment:
  sdk: '>=3.3.0 <4.0.0'

dependencies:
  flutter:
    sdk: flutter
  flutter_riverpod: ^2.5.1
  riverpod_annotation: ^2.3.5
  go_router: ^14.2.0
  dio: ^5.4.3
  web_socket_channel: ^3.0.1
  stomp_dart_client: ^1.1.0
  google_maps_flutter: ^2.6.1
  firebase_core: ^3.1.0
  firebase_messaging: ^15.0.2
  flutter_secure_storage: ^9.2.2
  image_picker: ^1.1.2
  url_launcher: ^6.3.0
  connectivity_plus: ^6.0.3
  intl: ^0.19.0
  cached_network_image: ^3.3.1

dev_dependencies:
  flutter_test:
    sdk: flutter
  riverpod_generator: ^2.4.0
  build_runner: ^2.4.11
  mockito: ^5.4.4
  flutter_lints: ^4.0.0

flutter:
  uses-material-design: true
  fonts:
    - family: Inter
      fonts:
        - asset: assets/fonts/Inter-Regular.ttf
        - asset: assets/fonts/Inter-Medium.ttf
          weight: 500
        - asset: assets/fonts/Inter-SemiBold.ttf
          weight: 600
        - asset: assets/fonts/Inter-Bold.ttf
          weight: 700
```

- [ ] **Step 3: Write app_theme.dart**

```dart
import 'package:flutter/material.dart';

class AppTheme {
  static const Color primary = Color(0xFF1E88E5);
  static const Color accent = Color(0xFF00BCD4);
  static const Color background = Color(0xFFF5F5F5);
  static const Color surface = Colors.white;
  static const Color error = Color(0xFFE53935);
  static const Color success = Color(0xFF43A047);
  static const Color textPrimary = Color(0xFF1A1A2E);
  static const Color textSecondary = Color(0xFF757575);

  static ThemeData get light => ThemeData(
    useMaterial3: true,
    colorScheme: ColorScheme.fromSeed(
      seedColor: primary,
      primary: primary,
      secondary: accent,
      surface: surface,
      background: background,
      error: error,
    ),
    fontFamily: 'Inter',
    appBarTheme: const AppBarTheme(
      backgroundColor: surface,
      foregroundColor: textPrimary,
      elevation: 0,
      centerTitle: true,
    ),
    elevatedButtonTheme: ElevatedButtonThemeData(
      style: ElevatedButton.styleFrom(
        backgroundColor: primary,
        foregroundColor: Colors.white,
        minimumSize: const Size(double.infinity, 52),
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
        textStyle: const TextStyle(fontWeight: FontWeight.w600, fontSize: 16),
      ),
    ),
    inputDecorationTheme: InputDecorationTheme(
      filled: true,
      fillColor: Colors.white,
      border: OutlineInputBorder(
        borderRadius: BorderRadius.circular(12),
        borderSide: const BorderSide(color: Color(0xFFE0E0E0)),
      ),
      enabledBorder: OutlineInputBorder(
        borderRadius: BorderRadius.circular(12),
        borderSide: const BorderSide(color: Color(0xFFE0E0E0)),
      ),
      focusedBorder: OutlineInputBorder(
        borderRadius: BorderRadius.circular(12),
        borderSide: const BorderSide(color: primary, width: 2),
      ),
      contentPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 14),
    ),
  );
}
```

- [ ] **Step 4: Write main.dart**

```dart
import 'package:firebase_core/firebase_core.dart';
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'app.dart';

void main() async {
  WidgetsFlutterBinding.ensureInitialized();
  await Firebase.initializeApp();
  runApp(const ProviderScope(child: CarBroApp()));
}
```

- [ ] **Step 5: Verify project runs**

Run: `flutter run`
Expected: App launches showing default Flutter counter screen (we'll replace it next)

- [ ] **Step 6: Commit**

```bash
git add . && git commit -m "chore: bootstrap Flutter client app with dependencies and theme"
```

---

## Task 2: Core Network Layer

**Files:**
- Create: `lib/core/network/api_endpoints.dart`
- Create: `lib/core/network/network_exception.dart`
- Create: `lib/core/network/dio_client.dart`
- Create: `lib/core/storage/secure_storage.dart`
- Test: `test/core/network/dio_client_test.dart`

- [ ] **Step 1: Write api_endpoints.dart**

```dart
class ApiEndpoints {
  static const String baseUrl = String.fromEnvironment(
    'API_BASE_URL',
    defaultValue: 'http://localhost:8080',
  );

  // Auth
  static const String sendOtp = '/api/auth/otp/send';
  static const String verifyOtp = '/api/auth/otp/verify';
  static const String refreshToken = '/api/auth/refresh';

  // Workers
  static const String workerRegister = '/api/workers/register';
  static const String workerStatus = '/api/workers/me/status';
  static const String workerNearby = '/api/workers/nearby';

  // Orders
  static const String orders = '/api/orders';
  static String orderById(String id) => '/api/orders/$id';
  static String orderStatus(String id) => '/api/orders/$id/status';
  static String orderCancel(String id) => '/api/orders/$id/cancel';
  static String orderEvidenceUrl(String id) => '/api/orders/$id/evidence/upload-url';
  static String orderEvidence(String id) => '/api/orders/$id/evidence';

  // Services
  static const String services = '/api/services';

  // Reviews
  static const String reviews = '/api/reviews';
  static String workerReviews(String id) => '/api/reviews/worker/$id';

  // Disputes
  static const String disputes = '/api/disputes';

  // Payments
  static const String paymentMethods = '/api/payments/methods';
  static const String applyPromo = '/api/orders/apply-promo';

  // Chat
  static String orderChat(String orderId) => '/api/chats/order/$orderId';
  static String orderChatMessages(String orderId) => '/api/chats/order/$orderId/messages';
  static const String supportChat = '/api/chats/support';
  static const String supportChatMessages = '/api/chats/support/messages';

  // Notifications
  static const String notifications = '/api/notifications';
  static String markNotificationRead(String id) => '/api/notifications/$id/read';
  static const String markAllNotificationsRead = '/api/notifications/read-all';
}
```

- [ ] **Step 2: Write secure_storage.dart**

```dart
import 'package:flutter_secure_storage/flutter_secure_storage.dart';

class SecureStorage {
  static const _storage = FlutterSecureStorage();
  static const _accessKey = 'access_token';
  static const _refreshKey = 'refresh_token';

  Future<void> saveTokens(String access, String refresh) async {
    await _storage.write(key: _accessKey, value: access);
    await _storage.write(key: _refreshKey, value: refresh);
  }

  Future<String?> readAccessToken() => _storage.read(key: _accessKey);
  Future<String?> readRefreshToken() => _storage.read(key: _refreshKey);

  Future<void> clearTokens() async {
    await _storage.delete(key: _accessKey);
    await _storage.delete(key: _refreshKey);
  }
}
```

- [ ] **Step 3: Write network_exception.dart**

```dart
class NetworkException implements Exception {
  final String message;
  final int? statusCode;

  const NetworkException(this.message, {this.statusCode});

  factory NetworkException.fromResponse(int statusCode, dynamic data) {
    final message = data is Map ? (data['message'] ?? 'Request failed') : 'Request failed';
    return NetworkException(message.toString(), statusCode: statusCode);
  }

  @override
  String toString() => 'NetworkException: $message (status: $statusCode)';
}
```

- [ ] **Step 4: Write dio_client.dart**

```dart
import 'package:dio/dio.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'api_endpoints.dart';
import 'network_exception.dart';
import '../storage/secure_storage.dart';

final dioClientProvider = Provider<DioClient>((ref) => DioClient());

class DioClient {
  final Dio _dio;
  final SecureStorage _storage = SecureStorage();

  DioClient() : _dio = Dio(BaseOptions(baseUrl: ApiEndpoints.baseUrl)) {
    _dio.interceptors.add(InterceptorsWrapper(
      onRequest: _addAuthHeader,
      onError: _handleError,
    ));
  }

  Future<void> _addAuthHeader(
      RequestOptions options, RequestInterceptorHandler handler) async {
    final token = await _storage.readAccessToken();
    if (token != null) {
      options.headers['Authorization'] = 'Bearer $token';
    }
    handler.next(options);
  }

  Future<void> _handleError(
      DioException error, ErrorInterceptorHandler handler) async {
    if (error.response?.statusCode == 401) {
      final refreshed = await _tryRefresh();
      if (refreshed) {
        final token = await _storage.readAccessToken();
        error.requestOptions.headers['Authorization'] = 'Bearer $token';
        final retry = await _dio.fetch(error.requestOptions);
        handler.resolve(retry);
        return;
      }
      await _storage.clearTokens();
    }
    handler.next(error);
  }

  Future<bool> _tryRefresh() async {
    final refreshToken = await _storage.readRefreshToken();
    if (refreshToken == null) return false;
    try {
      final resp = await Dio(BaseOptions(baseUrl: ApiEndpoints.baseUrl))
          .post(ApiEndpoints.refreshToken, data: {'refreshToken': refreshToken});
      final data = resp.data['data'];
      await _storage.saveTokens(data['accessToken'], data['refreshToken']);
      return true;
    } catch (_) {
      return false;
    }
  }

  Future<T> get<T>(String path, {Map<String, dynamic>? queryParams}) async {
    try {
      final resp = await _dio.get(path, queryParameters: queryParams);
      return resp.data['data'] as T;
    } on DioException catch (e) {
      throw _mapError(e);
    }
  }

  Future<T> post<T>(String path, {dynamic data}) async {
    try {
      final resp = await _dio.post(path, data: data);
      return resp.data['data'] as T;
    } on DioException catch (e) {
      throw _mapError(e);
    }
  }

  Future<T> patch<T>(String path, {dynamic data}) async {
    try {
      final resp = await _dio.patch(path, data: data);
      return resp.data['data'] as T;
    } on DioException catch (e) {
      throw _mapError(e);
    }
  }

  Future<void> delete(String path) async {
    try {
      await _dio.delete(path);
    } on DioException catch (e) {
      throw _mapError(e);
    }
  }

  NetworkException _mapError(DioException e) {
    if (e.response != null) {
      return NetworkException.fromResponse(e.response!.statusCode!, e.response!.data);
    }
    return NetworkException(e.message ?? 'Network error');
  }
}
```

- [ ] **Step 5: Write failing test**

```dart
// test/core/network/dio_client_test.dart
import 'package:flutter_test/flutter_test.dart';
import 'package:mockito/mockito.dart';
import 'package:client_app/core/network/network_exception.dart';

class MockDioClient {
  bool wasCalled = false;
  Future<dynamic> get(String path) async {
    wasCalled = true;
    return {'id': '123'};
  }
}

void main() {
  test('NetworkException fromResponse extracts message', () {
    final e = NetworkException.fromResponse(400, {'message': 'Phone required'});
    expect(e.message, 'Phone required');
    expect(e.statusCode, 400);
  });

  test('NetworkException with non-map data uses fallback message', () {
    final e = NetworkException.fromResponse(500, 'Internal Error');
    expect(e.message, 'Request failed');
  });
}
```

- [ ] **Step 6: Run test**

Run: `flutter test test/core/network/dio_client_test.dart`
Expected: PASS — 2 tests

- [ ] **Step 7: Commit**

```bash
git add . && git commit -m "feat(core): network layer with JWT interceptor and token refresh"
```

---

## Task 3: Auth Feature

**Files:**
- Create: `lib/features/auth/data/models/token_pair_model.dart`
- Create: `lib/features/auth/data/auth_remote_data_source.dart`
- Create: `lib/features/auth/data/auth_repository.dart`
- Create: `lib/features/auth/presentation/providers/auth_provider.dart`
- Create: `lib/features/auth/presentation/screens/{onboarding_screen,login_screen,otp_screen}.dart`
- Create: `lib/core/router/app_router.dart`
- Test: `test/features/auth/auth_repository_test.dart`

- [ ] **Step 1: Write data models**

```dart
// lib/features/auth/data/models/token_pair_model.dart
class TokenPairModel {
  final String accessToken;
  final String refreshToken;

  const TokenPairModel({required this.accessToken, required this.refreshToken});

  factory TokenPairModel.fromJson(Map<String, dynamic> json) => TokenPairModel(
        accessToken: json['accessToken'] as String,
        refreshToken: json['refreshToken'] as String,
      );
}
```

- [ ] **Step 2: Write auth_remote_data_source.dart**

```dart
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../data/models/token_pair_model.dart';
import '../../../../core/network/dio_client.dart';
import '../../../../core/network/api_endpoints.dart';

final authRemoteDataSourceProvider =
    Provider((ref) => AuthRemoteDataSource(ref.watch(dioClientProvider)));

class AuthRemoteDataSource {
  final DioClient _client;
  AuthRemoteDataSource(this._client);

  Future<void> sendOtp(String phone) =>
      _client.post(ApiEndpoints.sendOtp, data: {'phone': phone});

  Future<TokenPairModel> verifyOtp(String phone, String code, String role) async {
    final data = await _client.post<Map<String, dynamic>>(
      ApiEndpoints.verifyOtp,
      data: {'phone': phone, 'code': code, 'role': role},
    );
    return TokenPairModel.fromJson(data);
  }
}
```

- [ ] **Step 3: Write failing test**

```dart
// test/features/auth/auth_repository_test.dart
import 'package:flutter_test/flutter_test.dart';
import 'package:mockito/annotations.dart';
import 'package:mockito/mockito.dart';
import 'package:client_app/features/auth/data/auth_remote_data_source.dart';
import 'package:client_app/features/auth/data/auth_repository.dart';
import 'package:client_app/features/auth/data/models/token_pair_model.dart';
import 'package:client_app/core/storage/secure_storage.dart';
import 'package:client_app/core/network/network_exception.dart';

@GenerateMocks([AuthRemoteDataSource, SecureStorage])
import 'auth_repository_test.mocks.dart';

void main() {
  late MockAuthRemoteDataSource mockDataSource;
  late MockSecureStorage mockStorage;
  late AuthRepository repository;

  setUp(() {
    mockDataSource = MockAuthRemoteDataSource();
    mockStorage = MockSecureStorage();
    repository = AuthRepository(mockDataSource, mockStorage);
  });

  test('verifyOtp saves tokens on success', () async {
    final tokens = TokenPairModel(
      accessToken: 'access123',
      refreshToken: 'refresh456',
    );
    when(mockDataSource.verifyOtp(any, any, any))
        .thenAnswer((_) async => tokens);
    when(mockStorage.saveTokens(any, any)).thenAnswer((_) async {});

    await repository.verifyOtp('+37491234567', '123456', 'CLIENT');

    verify(mockStorage.saveTokens('access123', 'refresh456')).called(1);
  });

  test('verifyOtp propagates NetworkException on failure', () async {
    when(mockDataSource.verifyOtp(any, any, any))
        .thenThrow(const NetworkException('Invalid OTP', statusCode: 400));

    expect(
      () => repository.verifyOtp('+37491234567', 'wrong', 'CLIENT'),
      throwsA(isA<NetworkException>()),
    );
  });
}
```

- [ ] **Step 4: Run to verify failure**

Run: `flutter test test/features/auth/auth_repository_test.dart`
Expected: FAIL — missing generated mocks

- [ ] **Step 5: Implement auth_repository.dart**

```dart
import '../data/auth_remote_data_source.dart';
import '../data/models/token_pair_model.dart';
import '../../../../core/storage/secure_storage.dart';

class AuthRepository {
  final AuthRemoteDataSource _dataSource;
  final SecureStorage _storage;

  AuthRepository(this._dataSource, this._storage);

  Future<void> sendOtp(String phone) => _dataSource.sendOtp(phone);

  Future<void> verifyOtp(String phone, String code, String role) async {
    final tokens = await _dataSource.verifyOtp(phone, code, role);
    await _storage.saveTokens(tokens.accessToken, tokens.refreshToken);
  }

  Future<void> signOut() => _storage.clearTokens();
}
```

- [ ] **Step 6: Generate mocks and run test**

```bash
flutter pub run build_runner build --delete-conflicting-outputs
flutter test test/features/auth/auth_repository_test.dart
```
Expected: PASS — 2 tests

- [ ] **Step 7: Write auth_provider.dart**

```dart
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../data/auth_remote_data_source.dart';
import '../data/auth_repository.dart';
import '../../../../core/storage/secure_storage.dart';
import '../../../../core/network/dio_client.dart';

final authRepositoryProvider = Provider((ref) => AuthRepository(
  ref.watch(authRemoteDataSourceProvider),
  SecureStorage(),
));

enum AuthStatus { unknown, unauthenticated, authenticated }

final authStatusProvider = FutureProvider<AuthStatus>((ref) async {
  final storage = SecureStorage();
  final token = await storage.readAccessToken();
  return token != null ? AuthStatus.authenticated : AuthStatus.unauthenticated;
});

class AuthNotifier extends StateNotifier<AsyncValue<void>> {
  final AuthRepository _repository;
  AuthNotifier(this._repository) : super(const AsyncData(null));

  Future<void> sendOtp(String phone) async {
    state = const AsyncLoading();
    state = await AsyncValue.guard(() => _repository.sendOtp(phone));
  }

  Future<bool> verifyOtp(String phone, String code, String role) async {
    state = const AsyncLoading();
    final result = await AsyncValue.guard(() => _repository.verifyOtp(phone, code, role));
    state = result;
    return result is AsyncData;
  }

  Future<void> signOut() async {
    await _repository.signOut();
  }
}

final authNotifierProvider =
    StateNotifierProvider<AuthNotifier, AsyncValue<void>>(
        (ref) => AuthNotifier(ref.watch(authRepositoryProvider)));
```

- [ ] **Step 8: Write GoRouter config**

```dart
// lib/core/router/app_router.dart
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../../features/auth/presentation/screens/onboarding_screen.dart';
import '../../features/auth/presentation/screens/login_screen.dart';
import '../../features/auth/presentation/screens/otp_screen.dart';
import '../../features/home/presentation/screens/home_screen.dart';
import '../../features/auth/presentation/providers/auth_provider.dart';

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
      if (!isAuth && !isAuthRoute) return '/login';
      return null;
    },
    routes: [
      GoRoute(path: '/onboarding', builder: (_, __) => const OnboardingScreen()),
      GoRoute(path: '/login', builder: (_, __) => const LoginScreen()),
      GoRoute(
        path: '/otp',
        builder: (_, state) => OtpScreen(phone: state.extra as String),
      ),
      ShellRoute(
        builder: (context, state, child) => MainScaffold(child: child),
        routes: [
          GoRoute(path: '/home', builder: (_, __) => const HomeScreen()),
          GoRoute(path: '/orders', builder: (_, __) => const OrderHistoryScreen()),
          GoRoute(path: '/notifications', builder: (_, __) => const NotificationsScreen()),
          GoRoute(path: '/profile', builder: (_, __) => const ProfileScreen()),
        ],
      ),
    ],
  );
});
```

- [ ] **Step 9: Write OnboardingScreen**

```dart
// lib/features/auth/presentation/screens/onboarding_screen.dart
import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import '../../../../core/theme/app_theme.dart';

class OnboardingScreen extends StatefulWidget {
  const OnboardingScreen({super.key});
  @override
  State<OnboardingScreen> createState() => _OnboardingScreenState();
}

class _OnboardingScreenState extends State<OnboardingScreen> {
  final PageController _controller = PageController();
  int _currentPage = 0;

  final _pages = const [
    _OnboardingPage(
      emoji: '📍',
      title: 'Request Anywhere',
      subtitle: 'Pin your location and request a wash wherever you are in Yerevan.',
    ),
    _OnboardingPage(
      emoji: '🛵',
      title: 'We Come to You',
      subtitle: 'A Car-bro washer arrives on a moped with all equipment.',
    ),
    _OnboardingPage(
      emoji: '✨',
      title: 'Quick & Affordable',
      subtitle: 'Professional dry wash in under an hour. Less than a car wash center.',
    ),
  ];

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: AppTheme.background,
      body: SafeArea(
        child: Column(
          children: [
            Align(
              alignment: Alignment.topRight,
              child: TextButton(
                onPressed: () => context.go('/login'),
                child: const Text('Skip'),
              ),
            ),
            Expanded(
              child: PageView.builder(
                controller: _controller,
                onPageChanged: (i) => setState(() => _currentPage = i),
                itemCount: _pages.length,
                itemBuilder: (_, i) => _pages[i],
              ),
            ),
            Row(
              mainAxisAlignment: MainAxisAlignment.center,
              children: List.generate(_pages.length, (i) => AnimatedContainer(
                duration: const Duration(milliseconds: 300),
                margin: const EdgeInsets.symmetric(horizontal: 4),
                width: _currentPage == i ? 24 : 8,
                height: 8,
                decoration: BoxDecoration(
                  color: _currentPage == i ? AppTheme.primary : Colors.grey.shade300,
                  borderRadius: BorderRadius.circular(4),
                ),
              )),
            ),
            const SizedBox(height: 24),
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 24),
              child: ElevatedButton(
                onPressed: () {
                  if (_currentPage < _pages.length - 1) {
                    _controller.nextPage(
                        duration: const Duration(milliseconds: 300),
                        curve: Curves.easeInOut);
                  } else {
                    context.go('/login');
                  }
                },
                child: Text(_currentPage < _pages.length - 1 ? 'Next' : 'Get Started'),
              ),
            ),
            const SizedBox(height: 32),
          ],
        ),
      ),
    );
  }
}

class _OnboardingPage extends StatelessWidget {
  final String emoji;
  final String title;
  final String subtitle;
  const _OnboardingPage({required this.emoji, required this.title, required this.subtitle});

  @override
  Widget build(BuildContext context) => Padding(
    padding: const EdgeInsets.all(32),
    child: Column(
      mainAxisAlignment: MainAxisAlignment.center,
      children: [
        Text(emoji, style: const TextStyle(fontSize: 80)),
        const SizedBox(height: 32),
        Text(title,
            style: Theme.of(context).textTheme.headlineMedium?.copyWith(
                fontWeight: FontWeight.bold, color: AppTheme.textPrimary)),
        const SizedBox(height: 16),
        Text(subtitle,
            textAlign: TextAlign.center,
            style: Theme.of(context).textTheme.bodyLarge?.copyWith(
                color: AppTheme.textSecondary, height: 1.5)),
      ],
    ),
  );
}
```

- [ ] **Step 10: Write LoginScreen and OtpScreen**

```dart
// lib/features/auth/presentation/screens/login_screen.dart
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../providers/auth_provider.dart';
import '../../../../core/theme/app_theme.dart';

class LoginScreen extends ConsumerStatefulWidget {
  const LoginScreen({super.key});
  @override
  ConsumerState<LoginScreen> createState() => _LoginScreenState();
}

class _LoginScreenState extends ConsumerState<LoginScreen> {
  final _phoneController = TextEditingController();
  bool _loading = false;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      backgroundColor: AppTheme.background,
      appBar: AppBar(title: const Text('Car-bro')),
      body: Padding(
        padding: const EdgeInsets.all(24),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const SizedBox(height: 32),
            Text('Enter your phone number',
                style: Theme.of(context).textTheme.headlineSmall?.copyWith(
                    fontWeight: FontWeight.bold)),
            const SizedBox(height: 8),
            Text('We\'ll send you a verification code',
                style: TextStyle(color: AppTheme.textSecondary)),
            const SizedBox(height: 32),
            TextField(
              controller: _phoneController,
              keyboardType: TextInputType.phone,
              decoration: const InputDecoration(
                hintText: '+374 XX XXX XXX',
                prefixIcon: Icon(Icons.phone),
              ),
            ),
            const SizedBox(height: 24),
            ElevatedButton(
              onPressed: _loading ? null : _sendOtp,
              child: _loading
                  ? const SizedBox(width: 20, height: 20,
                      child: CircularProgressIndicator(color: Colors.white, strokeWidth: 2))
                  : const Text('Send OTP'),
            ),
          ],
        ),
      ),
    );
  }

  Future<void> _sendOtp() async {
    if (_phoneController.text.isEmpty) return;
    setState(() => _loading = true);
    try {
      await ref.read(authNotifierProvider.notifier).sendOtp(_phoneController.text);
      if (mounted) context.push('/otp', extra: _phoneController.text);
    } catch (e) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text(e.toString())));
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }
}
```

```dart
// lib/features/auth/presentation/screens/otp_screen.dart
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../providers/auth_provider.dart';

class OtpScreen extends ConsumerStatefulWidget {
  final String phone;
  const OtpScreen({super.key, required this.phone});
  @override
  ConsumerState<OtpScreen> createState() => _OtpScreenState();
}

class _OtpScreenState extends ConsumerState<OtpScreen> {
  final _otpController = TextEditingController();
  bool _loading = false;

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Verify OTP')),
      body: Padding(
        padding: const EdgeInsets.all(24),
        child: Column(
          children: [
            const SizedBox(height: 32),
            Text('Code sent to ${widget.phone}',
                style: const TextStyle(fontSize: 16)),
            const SizedBox(height: 24),
            TextField(
              controller: _otpController,
              keyboardType: TextInputType.number,
              maxLength: 6,
              decoration: const InputDecoration(hintText: '6-digit code'),
            ),
            const SizedBox(height: 24),
            ElevatedButton(
              onPressed: _loading ? null : _verify,
              child: _loading
                  ? const CircularProgressIndicator(color: Colors.white)
                  : const Text('Verify'),
            ),
          ],
        ),
      ),
    );
  }

  Future<void> _verify() async {
    setState(() => _loading = true);
    final success = await ref.read(authNotifierProvider.notifier)
        .verifyOtp(widget.phone, _otpController.text, 'CLIENT');
    if (mounted) {
      if (success) context.go('/home');
      else ScaffoldMessenger.of(context).showSnackBar(
          const SnackBar(content: Text('Invalid code, try again')));
    }
    if (mounted) setState(() => _loading = false);
  }
}
```

- [ ] **Step 11: Commit**

```bash
git add . && git commit -m "feat(auth): onboarding, OTP login, JWT storage, GoRouter guards"
```

---

## Task 4: Home Screen

**Files:**
- Create: `lib/features/home/presentation/screens/home_screen.dart`
- Create: `lib/features/home/presentation/providers/home_provider.dart`
- Create: `lib/app.dart` (with bottom nav shell)

- [ ] **Step 1: Write home_provider.dart**

```dart
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:geolocator/geolocator.dart';

final currentLocationProvider = FutureProvider<Position?>((ref) async {
  final permission = await Geolocator.checkPermission();
  if (permission == LocationPermission.denied) {
    final requested = await Geolocator.requestPermission();
    if (requested == LocationPermission.denied) return null;
  }
  return Geolocator.getCurrentPosition(
      desiredAccuracy: LocationAccuracy.high);
});

final nearbyWorkerCountProvider = StateProvider<int>((ref) => 0);
```

- [ ] **Step 2: Write home_screen.dart**

```dart
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:google_maps_flutter/google_maps_flutter.dart';
import '../providers/home_provider.dart';
import '../../../../core/theme/app_theme.dart';

class HomeScreen extends ConsumerWidget {
  const HomeScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final locationAsync = ref.watch(currentLocationProvider);
    final nearbyCount = ref.watch(nearbyWorkerCountProvider);

    return Scaffold(
      body: Stack(
        children: [
          locationAsync.when(
            data: (position) => GoogleMap(
              initialCameraPosition: CameraPosition(
                target: position != null
                    ? LatLng(position.latitude, position.longitude)
                    : const LatLng(40.1872, 44.5152),
                zoom: 15,
              ),
              myLocationEnabled: true,
              myLocationButtonEnabled: false,
            ),
            loading: () => const Center(child: CircularProgressIndicator()),
            error: (_, __) => const Center(child: Text('Location unavailable')),
          ),
          Positioned(
            top: 48,
            right: 16,
            child: Container(
              padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 6),
              decoration: BoxDecoration(
                color: AppTheme.success,
                borderRadius: BorderRadius.circular(20),
              ),
              child: Text(
                '$nearbyCount washers nearby',
                style: const TextStyle(color: Colors.white, fontWeight: FontWeight.w600),
              ),
            ),
          ),
          Positioned(
            bottom: 32,
            left: 24,
            right: 24,
            child: ElevatedButton(
              onPressed: () => context.push('/services'),
              child: const Text('Request a Wash'),
            ),
          ),
        ],
      ),
    );
  }
}
```

- [ ] **Step 3: Write app.dart with bottom nav shell**

```dart
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'core/router/app_router.dart';
import 'core/theme/app_theme.dart';

class CarBroApp extends ConsumerWidget {
  const CarBroApp({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final router = ref.watch(routerProvider);
    return MaterialApp.router(
      title: 'Car-bro',
      theme: AppTheme.light,
      routerConfig: router,
    );
  }
}

class MainScaffold extends ConsumerWidget {
  final Widget child;
  const MainScaffold({super.key, required this.child});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final location = GoRouterState.of(context).matchedLocation;
    final currentIndex = _indexFromLocation(location);

    return Scaffold(
      body: child,
      bottomNavigationBar: NavigationBar(
        selectedIndex: currentIndex,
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
          NavigationDestination(
            icon: Badge(child: Icon(Icons.notifications_outlined)),
            label: 'Alerts',
          ),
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
```

- [ ] **Step 4: Commit**

```bash
git add . && git commit -m "feat(home): map home screen, GPS location, bottom nav shell"
```

---

## Task 5: Service Selection

**Files:**
- Create: `lib/features/services/data/models/service_model.dart`
- Create: `lib/features/services/data/service_repository.dart`
- Create: `lib/features/services/presentation/providers/service_provider.dart`
- Create: `lib/features/services/presentation/screens/service_selection_screen.dart`
- Test: `test/features/services/service_repository_test.dart`

- [ ] **Step 1: Write service_model.dart**

```dart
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
    type: ServiceType.values.firstWhere((e) => e.name.toUpperCase() == json['type']),
    price: (json['price'] as num).toDouble(),
    currency: json['currency'] as String? ?? 'AMD',
    durationMinutes: json['durationMinutes'] as int? ?? 0,
    isActive: json['isActive'] as bool? ?? true,
  );
}
```

- [ ] **Step 2: Write service_repository.dart**

```dart
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../data/models/service_model.dart';
import '../../../../core/network/dio_client.dart';
import '../../../../core/network/api_endpoints.dart';

final serviceRepositoryProvider =
    Provider((ref) => ServiceRepository(ref.watch(dioClientProvider)));

class ServiceRepository {
  final DioClient _client;
  ServiceRepository(this._client);

  Future<List<ServiceModel>> getServices() async {
    final data = await _client.get<List<dynamic>>(ApiEndpoints.services);
    return data.map((e) => ServiceModel.fromJson(e as Map<String, dynamic>)).toList();
  }
}
```

- [ ] **Step 3: Write failing test**

```dart
// test/features/services/service_repository_test.dart
import 'package:flutter_test/flutter_test.dart';
import 'package:mockito/annotations.dart';
import 'package:mockito/mockito.dart';
import 'package:client_app/core/network/dio_client.dart';
import 'package:client_app/features/services/data/service_repository.dart';
import 'package:client_app/features/services/data/models/service_model.dart';

@GenerateMocks([DioClient])
import 'service_repository_test.mocks.dart';

void main() {
  late MockDioClient mockClient;
  late ServiceRepository repository;

  setUp(() {
    mockClient = MockDioClient();
    repository = ServiceRepository(mockClient);
  });

  test('getServices returns parsed service list', () async {
    when(mockClient.get<List<dynamic>>(any)).thenAnswer((_) async => [
      {
        'id': 's1', 'name': 'Quick Wash', 'description': 'Basic exterior',
        'type': 'FIXED', 'price': 3500, 'currency': 'AMD',
        'durationMinutes': 20, 'isActive': true
      }
    ]);

    final services = await repository.getServices();
    expect(services, hasLength(1));
    expect(services.first.name, 'Quick Wash');
    expect(services.first.price, 3500.0);
    expect(services.first.type, ServiceType.fixed);
  });
}
```

- [ ] **Step 4: Run to verify failure, generate mocks, run again**

```bash
flutter pub run build_runner build --delete-conflicting-outputs
flutter test test/features/services/service_repository_test.dart
```
Expected: PASS

- [ ] **Step 5: Write service_selection_screen.dart**

```dart
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:intl/intl.dart';
import '../data/service_repository.dart';
import '../data/models/service_model.dart';
import '../../../../core/theme/app_theme.dart';

final selectedServiceProvider = StateProvider<ServiceModel?>((ref) => null);
final selectedAddonsProvider = StateProvider<Set<String>>((ref) => {});
final promoCodeProvider = StateProvider<String?>((ref) => null);

final servicesProvider = FutureProvider((ref) =>
    ref.watch(serviceRepositoryProvider).getServices());

final orderTotalProvider = Provider<double>((ref) {
  final service = ref.watch(selectedServiceProvider);
  final addons = ref.watch(selectedAddonsProvider);
  final allServices = ref.watch(servicesProvider).value ?? [];
  double total = service?.price ?? 0;
  for (final id in addons) {
    final addon = allServices.firstWhere((s) => s.id == id, orElse: () => const ServiceModel(
        id: '', name: '', description: '', type: ServiceType.addon,
        price: 0, currency: 'AMD', durationMinutes: 0, isActive: true));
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
                decoration: const BoxDecoration(
                  color: Colors.white,
                  boxShadow: [BoxShadow(color: Colors.black12, blurRadius: 8, offset: Offset(0, -2))],
                ),
                child: Column(
                  children: [
                    Row(
                      mainAxisAlignment: MainAxisAlignment.spaceBetween,
                      children: [
                        const Text('Total', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 18)),
                        Text('${fmt.format(total)} AMD',
                            style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 18,
                                color: AppTheme.primary)),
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
        side: BorderSide(
          color: isSelected ? AppTheme.primary : Colors.transparent, width: 2),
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
                    Text(service.description, style: TextStyle(color: Colors.grey.shade600)),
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
```

- [ ] **Step 6: Commit**

```bash
git add . && git commit -m "feat(services): service selection with add-ons and live price total"
```

---

## Task 6: Assignment Modes

**Files:**
- Create: `lib/features/assignment/presentation/screens/{assignment_mode_screen,auto_assign_screen,broadcast_screen,client_pick_screen}.dart`
- Create: `lib/features/assignment/presentation/providers/assignment_provider.dart`

- [ ] **Step 1: Write assignment_mode_screen.dart**

```dart
import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import '../../../../core/theme/app_theme.dart';

class AssignmentModeScreen extends StatelessWidget {
  const AssignmentModeScreen({super.key});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('How to assign your washer?')),
      body: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          children: [
            _ModeCard(
              emoji: '⚡',
              title: 'Quick',
              subtitle: 'System picks the nearest available washer automatically',
              onTap: () => context.push('/auto-assign'),
            ),
            const SizedBox(height: 12),
            _ModeCard(
              emoji: '📡',
              title: 'Broadcast',
              subtitle: 'All nearby washers see your request — first to accept wins',
              onTap: () => context.push('/broadcast'),
            ),
            const SizedBox(height: 12),
            _ModeCard(
              emoji: '👤',
              title: 'Pick Yourself',
              subtitle: 'Browse nearby washers by rating and ETA, choose your favourite',
              onTap: () => context.push('/client-pick'),
            ),
          ],
        ),
      ),
    );
  }
}

class _ModeCard extends StatelessWidget {
  final String emoji;
  final String title;
  final String subtitle;
  final VoidCallback onTap;
  const _ModeCard({required this.emoji, required this.title,
      required this.subtitle, required this.onTap});

  @override
  Widget build(BuildContext context) => Card(
    shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(16)),
    child: InkWell(
      onTap: onTap,
      borderRadius: BorderRadius.circular(16),
      child: Padding(
        padding: const EdgeInsets.all(20),
        child: Row(
          children: [
            Text(emoji, style: const TextStyle(fontSize: 36)),
            const SizedBox(width: 16),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(title, style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 16)),
                  const SizedBox(height: 4),
                  Text(subtitle, style: TextStyle(color: AppTheme.textSecondary)),
                ],
              ),
            ),
            const Icon(Icons.chevron_right),
          ],
        ),
      ),
    ),
  );
}
```

- [ ] **Step 2: Write auto_assign_screen.dart**

```dart
import 'dart:async';
import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import '../../../../core/theme/app_theme.dart';

class AutoAssignScreen extends StatefulWidget {
  const AutoAssignScreen({super.key});
  @override
  State<AutoAssignScreen> createState() => _AutoAssignScreenState();
}

class _AutoAssignScreenState extends State<AutoAssignScreen> {
  Timer? _timer;
  int _seconds = 0;

  @override
  void initState() {
    super.initState();
    // Simulate auto-assign finding a washer after 3 seconds
    _timer = Timer(const Duration(seconds: 3), () {
      if (mounted) context.go('/order-tracking/demo-order-id');
    });
    // Also tick for display
    Timer.periodic(const Duration(seconds: 1), (t) {
      if (!mounted) { t.cancel(); return; }
      setState(() => _seconds++);
    });
  }

  @override
  void dispose() { _timer?.cancel(); super.dispose(); }

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Finding your washer...')),
    body: Center(
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          const SizedBox(width: 80, height: 80,
              child: CircularProgressIndicator(strokeWidth: 6)),
          const SizedBox(height: 32),
          const Text('Finding your washer',
              style: TextStyle(fontSize: 20, fontWeight: FontWeight.bold)),
          const SizedBox(height: 8),
          Text('Estimated wait: ~2 min',
              style: TextStyle(color: AppTheme.textSecondary)),
          const SizedBox(height: 48),
          TextButton(
            onPressed: () => context.pop(),
            child: const Text('Cancel'),
          ),
        ],
      ),
    ),
  );
}
```

- [ ] **Step 3: Write client_pick_screen.dart**

```dart
import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import '../../../../core/theme/app_theme.dart';

// Hardcoded sample data — replace with API call in production
const _sampleWashers = [
  {'name': 'Armen K.', 'rating': 4.8, 'jobs': 127, 'distanceKm': 1.2, 'etaMin': 5},
  {'name': 'Davit S.', 'rating': 4.6, 'jobs': 89, 'distanceKm': 1.8, 'etaMin': 7},
  {'name': 'Gor M.', 'rating': 4.3, 'jobs': 45, 'distanceKm': 2.4, 'etaMin': 10},
];

class ClientPickScreen extends StatelessWidget {
  const ClientPickScreen({super.key});

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Choose a Washer')),
    body: ListView.builder(
      padding: const EdgeInsets.all(16),
      itemCount: _sampleWashers.length,
      itemBuilder: (_, i) {
        final w = _sampleWashers[i];
        return Card(
          margin: const EdgeInsets.only(bottom: 12),
          shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
          child: ListTile(
            contentPadding: const EdgeInsets.all(16),
            leading: CircleAvatar(
              backgroundColor: AppTheme.primary,
              child: Text(w['name'].toString().substring(0, 1),
                  style: const TextStyle(color: Colors.white, fontWeight: FontWeight.bold)),
            ),
            title: Text(w['name'].toString(),
                style: const TextStyle(fontWeight: FontWeight.bold)),
            subtitle: Row(
              children: [
                const Icon(Icons.star, color: Colors.amber, size: 14),
                Text(' ${w['rating']}  •  ${w['jobs']} jobs  •  ${w['distanceKm']} km'),
              ],
            ),
            trailing: Column(
              mainAxisAlignment: MainAxisAlignment.center,
              children: [
                Text('~${w['etaMin']} min',
                    style: const TextStyle(fontWeight: FontWeight.bold, color: AppTheme.primary)),
                const Text('ETA', style: TextStyle(fontSize: 11, color: Colors.grey)),
              ],
            ),
            onTap: () => context.go('/order-tracking/demo-order-id'),
          ),
        );
      },
    ),
  );
}
```

- [ ] **Step 4: Commit**

```bash
git add . && git commit -m "feat(assignment): assignment mode selection, auto-assign, client pick screens"
```

---

## Task 7: Order Tracking

**Files:**
- Create: `lib/features/orders/data/models/order_model.dart`
- Create: `lib/features/orders/data/order_websocket_service.dart`
- Create: `lib/features/orders/presentation/providers/order_provider.dart`
- Create: `lib/features/orders/presentation/screens/order_tracking_screen.dart`
- Test: `test/features/orders/order_provider_test.dart`

- [ ] **Step 1: Write order_model.dart**

```dart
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
      completionEvidenceUrls: (json['completionEvidenceUrls'] as List?)
              ?.map((e) => e as String).toList() ?? [],
    );
  }
}
```

- [ ] **Step 2: Write order_tracking_screen.dart**

```dart
import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:url_launcher/url_launcher.dart';
import '../../../../core/theme/app_theme.dart';

class OrderTrackingScreen extends StatelessWidget {
  final String orderId;
  const OrderTrackingScreen({super.key, required this.orderId});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Order Tracking'),
        actions: [
          IconButton(
            icon: const Icon(Icons.chat_bubble_outline),
            onPressed: () => context.push('/chat/$orderId'),
          ),
        ],
      ),
      body: Column(
        children: [
          // Map placeholder
          Expanded(
            child: Container(
              color: Colors.grey.shade200,
              child: const Center(
                child: Column(
                  mainAxisAlignment: MainAxisAlignment.center,
                  children: [
                    Icon(Icons.map, size: 64, color: Colors.grey),
                    SizedBox(height: 8),
                    Text('Live tracking map', style: TextStyle(color: Colors.grey)),
                  ],
                ),
              ),
            ),
          ),
          // Status panel
          Container(
            padding: const EdgeInsets.all(16),
            decoration: const BoxDecoration(
              color: Colors.white,
              boxShadow: [BoxShadow(color: Colors.black12, blurRadius: 8)],
            ),
            child: Column(
              children: [
                // Washer info row
                Row(
                  children: [
                    const CircleAvatar(
                      backgroundColor: AppTheme.primary,
                      child: Text('AK', style: TextStyle(color: Colors.white)),
                    ),
                    const SizedBox(width: 12),
                    const Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text('Armen K.', style: TextStyle(fontWeight: FontWeight.bold)),
                          Text('ETA: ~6 min', style: TextStyle(color: AppTheme.textSecondary)),
                        ],
                      ),
                    ),
                    IconButton(
                      icon: const Icon(Icons.phone, color: AppTheme.primary),
                      onPressed: () => launchUrl(Uri.parse('tel:+37491234567')),
                    ),
                  ],
                ),
                const SizedBox(height: 16),
                // Status timeline
                _StatusTimeline(currentStatus: 'EN_ROUTE'),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _StatusTimeline extends StatelessWidget {
  final String currentStatus;
  const _StatusTimeline({required this.currentStatus});

  @override
  Widget build(BuildContext context) {
    final steps = ['ASSIGNED', 'EN_ROUTE', 'IN_PROGRESS', 'COMPLETED'];
    final currentIdx = steps.indexOf(currentStatus);
    return Row(
      children: steps.asMap().entries.map((e) {
        final idx = e.key;
        final step = e.value;
        final isDone = idx <= currentIdx;
        return Expanded(
          child: Column(
            children: [
              Container(
                width: 24, height: 24,
                decoration: BoxDecoration(
                  color: isDone ? AppTheme.success : Colors.grey.shade300,
                  shape: BoxShape.circle,
                ),
                child: isDone
                    ? const Icon(Icons.check, color: Colors.white, size: 14)
                    : null,
              ),
              const SizedBox(height: 4),
              Text(step.replaceAll('_', ' '),
                  style: TextStyle(
                    fontSize: 9,
                    color: isDone ? AppTheme.success : Colors.grey,
                    fontWeight: isDone ? FontWeight.bold : FontWeight.normal,
                  ),
                  textAlign: TextAlign.center),
            ],
          ),
        );
      }).toList(),
    );
  }
}
```

- [ ] **Step 3: Commit**

```bash
git add . && git commit -m "feat(orders): order tracking with live status timeline and washer phone"
```

---

## Task 8: Chat Feature

**Files:**
- Create: `lib/features/chat/data/models/message_model.dart`
- Create: `lib/features/chat/data/chat_repository.dart`
- Create: `lib/features/chat/presentation/providers/chat_provider.dart`
- Create: `lib/features/chat/presentation/screens/chat_screen.dart`
- Test: `test/features/chat/chat_provider_test.dart`

- [ ] **Step 1: Write message_model.dart**

```dart
class MessageModel {
  final String id;
  final String chatId;
  final String senderId;
  final String senderDisplayName;
  final String senderRole;
  final String body;
  final DateTime sentAt;

  const MessageModel({
    required this.id, required this.chatId, required this.senderId,
    required this.senderDisplayName, required this.senderRole,
    required this.body, required this.sentAt,
  });

  factory MessageModel.fromJson(Map<String, dynamic> json) => MessageModel(
    id: json['id'] as String,
    chatId: json['chatId'] as String,
    senderId: json['senderId'] as String,
    senderDisplayName: json['senderDisplayName'] as String,
    senderRole: json['senderRole'] as String,
    body: json['body'] as String,
    sentAt: DateTime.parse(json['sentAt'] as String),
  );
}
```

- [ ] **Step 2: Write chat_repository.dart**

```dart
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../data/models/message_model.dart';
import '../../../../core/network/dio_client.dart';
import '../../../../core/network/api_endpoints.dart';

final chatRepositoryProvider =
    Provider((ref) => ChatRepository(ref.watch(dioClientProvider)));

class ChatRepository {
  final DioClient _client;
  ChatRepository(this._client);

  Future<List<MessageModel>> getOrderChatHistory(String orderId) async {
    final data = await _client.get<Map<String, dynamic>>(ApiEndpoints.orderChat(orderId));
    final chatId = data['id'] as String;
    final messages = await _client.get<List<dynamic>>(
        '/api/chats/$chatId/messages');
    return messages.map((e) => MessageModel.fromJson(e as Map<String, dynamic>)).toList();
  }

  Future<void> sendOrderChatMessage(String orderId, String body) =>
      _client.post(ApiEndpoints.orderChatMessages(orderId), data: {'body': body});

  Future<List<MessageModel>> getSupportChatHistory() async {
    final data = await _client.get<Map<String, dynamic>>(ApiEndpoints.supportChat);
    final chatId = data['id'] as String;
    final messages = await _client.get<List<dynamic>>('/api/chats/$chatId/messages');
    return messages.map((e) => MessageModel.fromJson(e as Map<String, dynamic>)).toList();
  }

  Future<void> sendSupportMessage(String body) =>
      _client.post(ApiEndpoints.supportChatMessages, data: {'body': body});
}
```

- [ ] **Step 3: Write chat_provider.dart**

```dart
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../data/chat_repository.dart';
import '../data/models/message_model.dart';

final orderChatProvider = StateNotifierProvider.family<ChatNotifier,
    AsyncValue<List<MessageModel>>, String>((ref, orderId) =>
        ChatNotifier(ref.watch(chatRepositoryProvider), orderId: orderId));

final supportChatProvider =
    StateNotifierProvider<SupportChatNotifier, AsyncValue<List<MessageModel>>>(
        (ref) => SupportChatNotifier(ref.watch(chatRepositoryProvider)));

class ChatNotifier extends StateNotifier<AsyncValue<List<MessageModel>>> {
  final ChatRepository _repository;
  final String orderId;

  ChatNotifier(this._repository, {required this.orderId})
      : super(const AsyncLoading()) {
    load();
  }

  Future<void> load() async {
    state = const AsyncLoading();
    state = await AsyncValue.guard(
        () => _repository.getOrderChatHistory(orderId));
  }

  void addMessage(MessageModel msg) {
    final current = state.value ?? [];
    state = AsyncData([...current, msg]);
  }

  Future<void> send(String body) async {
    await _repository.sendOrderChatMessage(orderId, body);
  }
}

class SupportChatNotifier extends StateNotifier<AsyncValue<List<MessageModel>>> {
  final ChatRepository _repository;
  SupportChatNotifier(this._repository) : super(const AsyncLoading()) { load(); }

  Future<void> load() async {
    state = const AsyncLoading();
    state = await AsyncValue.guard(() => _repository.getSupportChatHistory());
  }

  void addMessage(MessageModel msg) {
    final current = state.value ?? [];
    state = AsyncData([...current, msg]);
  }

  Future<void> send(String body) async {
    await _repository.sendSupportMessage(body);
  }
}
```

- [ ] **Step 4: Write chat_screen.dart**

```dart
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../providers/chat_provider.dart';
import '../data/models/message_model.dart';
import '../../../../core/theme/app_theme.dart';

class ChatScreen extends ConsumerStatefulWidget {
  final String orderId;
  final String otherPartyName;
  final String? otherPartyPhone;
  const ChatScreen({super.key, required this.orderId,
      required this.otherPartyName, this.otherPartyPhone});

  @override
  ConsumerState<ChatScreen> createState() => _ChatScreenState();
}

class _ChatScreenState extends ConsumerState<ChatScreen> {
  final _controller = TextEditingController();
  final _scrollController = ScrollController();
  String? _currentUserId;

  @override
  Widget build(BuildContext context) {
    final chatAsync = ref.watch(orderChatProvider(widget.orderId));

    return Scaffold(
      appBar: AppBar(
        title: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(widget.otherPartyName,
                style: const TextStyle(fontWeight: FontWeight.bold)),
            if (widget.otherPartyPhone != null)
              Text(widget.otherPartyPhone!,
                  style: const TextStyle(fontSize: 12, color: AppTheme.textSecondary)),
          ],
        ),
      ),
      body: Column(
        children: [
          Expanded(
            child: chatAsync.when(
              data: (messages) => ListView.builder(
                controller: _scrollController,
                padding: const EdgeInsets.all(16),
                itemCount: messages.length,
                itemBuilder: (_, i) => _MessageBubble(
                  message: messages[i],
                  isMe: messages[i].senderId == _currentUserId,
                ),
              ),
              loading: () => const Center(child: CircularProgressIndicator()),
              error: (e, _) => Center(child: Text('Error: $e')),
            ),
          ),
          Container(
            padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 8),
            decoration: const BoxDecoration(
              color: Colors.white,
              boxShadow: [BoxShadow(color: Colors.black12, blurRadius: 4)],
            ),
            child: Row(
              children: [
                Expanded(
                  child: TextField(
                    controller: _controller,
                    decoration: const InputDecoration(hintText: 'Type a message...'),
                    maxLines: null,
                  ),
                ),
                const SizedBox(width: 8),
                IconButton(
                  icon: const Icon(Icons.send, color: AppTheme.primary),
                  onPressed: _sendMessage,
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }

  Future<void> _sendMessage() async {
    final text = _controller.text.trim();
    if (text.isEmpty) return;
    _controller.clear();
    await ref.read(orderChatProvider(widget.orderId).notifier).send(text);
  }
}

class _MessageBubble extends StatelessWidget {
  final MessageModel message;
  final bool isMe;
  const _MessageBubble({required this.message, required this.isMe});

  @override
  Widget build(BuildContext context) => Align(
    alignment: isMe ? Alignment.centerRight : Alignment.centerLeft,
    child: Container(
      margin: const EdgeInsets.only(bottom: 8),
      padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 10),
      constraints: BoxConstraints(maxWidth: MediaQuery.of(context).size.width * 0.75),
      decoration: BoxDecoration(
        color: isMe ? AppTheme.primary : Colors.grey.shade200,
        borderRadius: BorderRadius.only(
          topLeft: const Radius.circular(16),
          topRight: const Radius.circular(16),
          bottomLeft: Radius.circular(isMe ? 16 : 4),
          bottomRight: Radius.circular(isMe ? 4 : 16),
        ),
      ),
      child: Text(
        message.body,
        style: TextStyle(color: isMe ? Colors.white : AppTheme.textPrimary),
      ),
    ),
  );
}
```

- [ ] **Step 5: Commit**

```bash
git add . && git commit -m "feat(chat): order chat and support chat with message bubbles"
```

---

## Task 9: Reviews & Disputes

**Files:**
- Create: `lib/features/reviews/data/review_repository.dart`
- Create: `lib/features/reviews/presentation/screens/{review_screen,dispute_screen}.dart`
- Create: `lib/features/reviews/presentation/widgets/star_rating_widget.dart`

- [ ] **Step 1: Write review_repository.dart**

```dart
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../../core/network/dio_client.dart';
import '../../../../core/network/api_endpoints.dart';
import '../../../../core/network/network_exception.dart';

final reviewRepositoryProvider =
    Provider((ref) => ReviewRepository(ref.watch(dioClientProvider)));

class ReviewRepository {
  final DioClient _client;
  ReviewRepository(this._client);

  Future<void> submitReview(String orderId, int rating, String? comment) =>
      _client.post(ApiEndpoints.reviews, data: {
        'orderId': orderId,
        'rating': rating,
        if (comment != null && comment.isNotEmpty) 'comment': comment,
      });

  Future<void> openDispute(String orderId, String reason,
      List<String> evidenceUrls, String? description) {
    if (evidenceUrls.isEmpty) {
      throw const NetworkException('At least one evidence file is required');
    }
    return _client.post(ApiEndpoints.disputes, data: {
      'orderId': orderId,
      'reason': reason,
      'evidenceUrls': evidenceUrls,
      if (description != null) 'description': description,
    });
  }
}
```

- [ ] **Step 2: Write star_rating_widget.dart**

```dart
import 'package:flutter/material.dart';

class StarRatingWidget extends StatefulWidget {
  final int initialRating;
  final ValueChanged<int> onChanged;
  const StarRatingWidget({super.key, this.initialRating = 0, required this.onChanged});

  @override
  State<StarRatingWidget> createState() => _StarRatingWidgetState();
}

class _StarRatingWidgetState extends State<StarRatingWidget> {
  late int _rating;

  @override
  void initState() {
    super.initState();
    _rating = widget.initialRating;
  }

  @override
  Widget build(BuildContext context) => Row(
    mainAxisAlignment: MainAxisAlignment.center,
    children: List.generate(5, (i) => GestureDetector(
      onTap: () {
        setState(() => _rating = i + 1);
        widget.onChanged(i + 1);
      },
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 4),
        child: Icon(
          i < _rating ? Icons.star : Icons.star_border,
          color: Colors.amber,
          size: 40,
        ),
      ),
    )),
  );
}
```

- [ ] **Step 3: Write review_screen.dart**

```dart
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../widgets/star_rating_widget.dart';
import '../data/review_repository.dart';
import '../../../../core/theme/app_theme.dart';

class ReviewScreen extends ConsumerStatefulWidget {
  final String orderId;
  final String washerName;
  const ReviewScreen({super.key, required this.orderId, required this.washerName});

  @override
  ConsumerState<ReviewScreen> createState() => _ReviewScreenState();
}

class _ReviewScreenState extends ConsumerState<ReviewScreen> {
  int _rating = 0;
  final _commentController = TextEditingController();
  bool _loading = false;

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Rate your washer')),
    body: Padding(
      padding: const EdgeInsets.all(24),
      child: Column(
        children: [
          const SizedBox(height: 16),
          Text(widget.washerName,
              style: const TextStyle(fontWeight: FontWeight.bold, fontSize: 20)),
          const SizedBox(height: 24),
          StarRatingWidget(onChanged: (r) => setState(() => _rating = r)),
          const SizedBox(height: 24),
          TextField(
            controller: _commentController,
            maxLines: 3,
            decoration: const InputDecoration(hintText: 'Optional comment...'),
          ),
          const Spacer(),
          ElevatedButton(
            onPressed: _rating == 0 || _loading ? null : _submit,
            child: _loading
                ? const CircularProgressIndicator(color: Colors.white)
                : const Text('Submit Review'),
          ),
          TextButton(
            onPressed: () => context.go('/home'),
            child: const Text('Skip'),
          ),
        ],
      ),
    ),
  );

  Future<void> _submit() async {
    setState(() => _loading = true);
    try {
      await ref.read(reviewRepositoryProvider).submitReview(
          widget.orderId, _rating, _commentController.text);
      if (mounted) context.go('/home');
    } catch (e) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text(e.toString())));
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }
}
```

- [ ] **Step 4: Write dispute_screen.dart**

```dart
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:image_picker/image_picker.dart';
import '../data/review_repository.dart';
import '../../../../core/theme/app_theme.dart';

const _reasons = ['SCRATCH_DAMAGE', 'INCOMPLETE_JOB', 'NO_SHOW', 'OTHER'];
const _reasonLabels = ['Scratch / Damage', 'Incomplete Job', 'No-show', 'Other'];

class DisputeScreen extends ConsumerStatefulWidget {
  final String orderId;
  const DisputeScreen({super.key, required this.orderId});

  @override
  ConsumerState<DisputeScreen> createState() => _DisputeScreenState();
}

class _DisputeScreenState extends ConsumerState<DisputeScreen> {
  String? _reason;
  final _descController = TextEditingController();
  final List<String> _evidenceUrls = [];
  bool _loading = false;

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Open Dispute')),
    body: SingleChildScrollView(
      padding: const EdgeInsets.all(24),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          const Text('Reason', style: TextStyle(fontWeight: FontWeight.bold)),
          const SizedBox(height: 8),
          DropdownButtonFormField<String>(
            value: _reason,
            items: List.generate(_reasons.length, (i) => DropdownMenuItem(
              value: _reasons[i],
              child: Text(_reasonLabels[i]),
            )),
            onChanged: (v) => setState(() => _reason = v),
            decoration: const InputDecoration(hintText: 'Select reason'),
          ),
          const SizedBox(height: 16),
          const Text('Evidence (required — min 1 photo/video)',
              style: TextStyle(fontWeight: FontWeight.bold)),
          const SizedBox(height: 8),
          GestureDetector(
            onTap: _pickEvidence,
            child: Container(
              height: 100,
              decoration: BoxDecoration(
                border: Border.all(color: Colors.grey.shade300, width: 2),
                borderRadius: BorderRadius.circular(12),
                color: Colors.grey.shade50,
              ),
              child: const Center(
                child: Column(
                  mainAxisAlignment: MainAxisAlignment.center,
                  children: [
                    Icon(Icons.camera_alt_outlined, color: Colors.grey, size: 32),
                    SizedBox(height: 8),
                    Text('Upload Photo / Video', style: TextStyle(color: Colors.grey)),
                  ],
                ),
              ),
            ),
          ),
          if (_evidenceUrls.isNotEmpty) ...[
            const SizedBox(height: 8),
            Text('${_evidenceUrls.length} file(s) ready',
                style: const TextStyle(color: AppTheme.success)),
          ],
          const SizedBox(height: 16),
          TextField(
            controller: _descController,
            maxLines: 4,
            decoration: const InputDecoration(hintText: 'Describe the issue (optional)'),
          ),
          const SizedBox(height: 32),
          ElevatedButton(
            onPressed: _reason == null || _evidenceUrls.isEmpty || _loading ? null : _submit,
            style: ElevatedButton.styleFrom(backgroundColor: AppTheme.error),
            child: _loading
                ? const CircularProgressIndicator(color: Colors.white)
                : const Text('Submit Dispute'),
          ),
        ],
      ),
    ),
  );

  Future<void> _pickEvidence() async {
    final picker = ImagePicker();
    final file = await picker.pickImage(source: ImageSource.gallery);
    if (file != null) {
      // In production: upload to S3 presigned URL, add returned URL
      setState(() => _evidenceUrls.add('https://s3/evidence-${DateTime.now().millisecondsSinceEpoch}.jpg'));
    }
  }

  Future<void> _submit() async {
    setState(() => _loading = true);
    try {
      await ref.read(reviewRepositoryProvider).openDispute(
          widget.orderId, _reason!, _evidenceUrls, _descController.text);
      if (mounted) {
        ScaffoldMessenger.of(context).showSnackBar(
            const SnackBar(content: Text('Dispute submitted. We\'ll review it within 48h.')));
        context.go('/home');
      }
    } catch (e) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(
          SnackBar(content: Text(e.toString())));
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }
}
```

- [ ] **Step 5: Commit**

```bash
git add . && git commit -m "feat(reviews): star rating, review submission, dispute filing with evidence"
```

---

## Task 10: Notifications, Profile & FCM

**Files:**
- Create: `lib/features/notifications/data/notification_repository.dart`
- Create: `lib/features/notifications/presentation/screens/notifications_screen.dart`
- Create: `lib/features/profile/presentation/screens/profile_screen.dart`

- [ ] **Step 1: Write notifications_screen.dart**

```dart
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../../core/theme/app_theme.dart';

// Provider for demo — replace with real API call
final _sampleNotifications = [
  {'title': 'Washer assigned', 'body': 'Armen K. is on his way to you', 'read': false},
  {'title': 'Order complete', 'body': 'Your car is clean! Tap to review', 'read': false},
  {'title': 'Dispute resolved', 'body': 'Your dispute has been resolved in your favor', 'read': true},
];

class NotificationsScreen extends StatelessWidget {
  const NotificationsScreen({super.key});

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Notifications'),
        actions: [TextButton(onPressed: () {}, child: const Text('Mark all read'))]),
    body: ListView.separated(
      itemCount: _sampleNotifications.length,
      separatorBuilder: (_, __) => const Divider(height: 1),
      itemBuilder: (_, i) {
        final n = _sampleNotifications[i];
        return ListTile(
          leading: CircleAvatar(
            backgroundColor: n['read'] as bool
                ? Colors.grey.shade200 : AppTheme.primary.withOpacity(0.15),
            child: Icon(Icons.notifications,
                color: n['read'] as bool ? Colors.grey : AppTheme.primary, size: 20),
          ),
          title: Text(n['title'] as String,
              style: TextStyle(
                  fontWeight: n['read'] as bool ? FontWeight.normal : FontWeight.bold)),
          subtitle: Text(n['body'] as String),
          tileColor: n['read'] as bool ? null : AppTheme.primary.withOpacity(0.03),
        );
      },
    ),
  );
}
```

- [ ] **Step 2: Write profile_screen.dart**

```dart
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
          child: CircleAvatar(
            radius: 40,
            backgroundColor: AppTheme.primary,
            child: const Text('AP',
                style: TextStyle(fontSize: 24, color: Colors.white, fontWeight: FontWeight.bold)),
          ),
        ),
        const SizedBox(height: 12),
        const Center(
          child: Text('Ani Petrosyan',
              style: TextStyle(fontWeight: FontWeight.bold, fontSize: 18)),
        ),
        const Center(child: Text('+374 77 123 456', style: TextStyle(color: Colors.grey))),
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
```

- [ ] **Step 3: Set up FCM in main.dart**

```dart
// Updated main.dart
import 'package:firebase_core/firebase_core.dart';
import 'package:firebase_messaging/firebase_messaging.dart';
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'app.dart';

@pragma('vm:entry-point')
Future<void> _firebaseMessagingBackgroundHandler(RemoteMessage message) async {
  await Firebase.initializeApp();
  debugPrint('Background FCM: ${message.messageId}');
}

void main() async {
  WidgetsFlutterBinding.ensureInitialized();
  await Firebase.initializeApp();
  FirebaseMessaging.onBackgroundMessage(_firebaseMessagingBackgroundHandler);
  await FirebaseMessaging.instance.requestPermission();
  runApp(const ProviderScope(child: CarBroApp()));
}
```

- [ ] **Step 4: Commit**

```bash
git add . && git commit -m "feat(profile,notifications): notifications screen, profile, FCM setup"
```

---

## Task 11: Order History & Polish

**Files:**
- Create: `lib/features/orders/presentation/screens/{order_history_screen,order_detail_screen,order_complete_screen}.dart`

- [ ] **Step 1: Write order_history_screen.dart**

```dart
import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:intl/intl.dart';
import '../../../../core/theme/app_theme.dart';

// Sample data — replace with real API call
final _sampleOrders = [
  {'id': 'o1', 'date': '28 May 2026', 'service': 'Standard Wash', 'washer': 'Armen K.',
   'amount': 5500.0, 'status': 'COMPLETED'},
  {'id': 'o2', 'date': '22 May 2026', 'service': 'Quick Wash', 'washer': 'Davit S.',
   'amount': 3500.0, 'status': 'COMPLETED'},
  {'id': 'o3', 'date': '15 May 2026', 'service': 'Premium', 'washer': 'Gor M.',
   'amount': 8000.0, 'status': 'DISPUTED'},
];

class OrderHistoryScreen extends StatelessWidget {
  const OrderHistoryScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final fmt = NumberFormat('#,##0', 'en_US');
    return Scaffold(
      appBar: AppBar(title: const Text('My Orders')),
      body: ListView.separated(
        itemCount: _sampleOrders.length,
        separatorBuilder: (_, __) => const Divider(height: 1),
        itemBuilder: (_, i) {
          final o = _sampleOrders[i];
          final isDisputed = o['status'] == 'DISPUTED';
          return ListTile(
            title: Text(o['service'] as String,
                style: const TextStyle(fontWeight: FontWeight.bold)),
            subtitle: Text('${o['washer']} • ${o['date']}'),
            trailing: Column(
              mainAxisAlignment: MainAxisAlignment.center,
              crossAxisAlignment: CrossAxisAlignment.end,
              children: [
                Text('${fmt.format(o['amount'])} AMD',
                    style: const TextStyle(fontWeight: FontWeight.w600)),
                Container(
                  padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 2),
                  decoration: BoxDecoration(
                    color: isDisputed
                        ? Colors.orange.shade100 : Colors.green.shade100,
                    borderRadius: BorderRadius.circular(8),
                  ),
                  child: Text(
                    o['status'] as String,
                    style: TextStyle(
                      fontSize: 11, fontWeight: FontWeight.w600,
                      color: isDisputed ? Colors.orange.shade800 : Colors.green.shade800,
                    ),
                  ),
                ),
              ],
            ),
            onTap: () => context.push('/orders/${o['id']}'),
          );
        },
      ),
    );
  }
}
```

- [ ] **Step 2: Write order_complete_screen.dart**

```dart
import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:intl/intl.dart';
import '../../../../core/theme/app_theme.dart';

class OrderCompleteScreen extends ConsumerWidget {
  final String orderId;
  const OrderCompleteScreen({super.key, required this.orderId});

  @override
  Widget build(BuildContext context, ref) {
    final fmt = NumberFormat('#,##0', 'en_US');
    return Scaffold(
      body: SafeArea(
        child: Padding(
          padding: const EdgeInsets.all(24),
          child: Column(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              Container(
                width: 80, height: 80,
                decoration: const BoxDecoration(
                  color: AppTheme.success, shape: BoxShape.circle),
                child: const Icon(Icons.check, color: Colors.white, size: 48),
              ),
              const SizedBox(height: 24),
              const Text('Your car is clean!',
                  style: TextStyle(fontWeight: FontWeight.bold, fontSize: 24)),
              const SizedBox(height: 8),
              Text('${fmt.format(5500)} AMD charged',
                  style: const TextStyle(color: AppTheme.textSecondary, fontSize: 16)),
              const SizedBox(height: 48),
              ElevatedButton(
                onPressed: () => context.push('/review/$orderId', extra: 'Armen K.'),
                child: const Text('Rate Your Washer'),
              ),
              const SizedBox(height: 12),
              TextButton(
                onPressed: () => context.go('/home'),
                child: const Text('Back to Home'),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
```

- [ ] **Step 3: Add connectivity offline banner to AppLayout**

```dart
// In main_scaffold, wrap body with ConnectivityWidget
// lib/core/widgets/offline_banner.dart
import 'package:connectivity_plus/connectivity_plus.dart';
import 'package:flutter/material.dart';

class OfflineBanner extends StatelessWidget {
  const OfflineBanner({super.key});

  @override
  Widget build(BuildContext context) {
    return StreamBuilder<List<ConnectivityResult>>(
      stream: Connectivity().onConnectivityChanged,
      builder: (context, snapshot) {
        final isOffline = snapshot.data?.every(
            (r) => r == ConnectivityResult.none) ?? false;
        if (!isOffline) return const SizedBox.shrink();
        return Container(
          color: Colors.red,
          padding: const EdgeInsets.symmetric(vertical: 6),
          child: const Center(
            child: Text('No internet connection',
                style: TextStyle(color: Colors.white, fontWeight: FontWeight.w600)),
          ),
        );
      },
    );
  }
}
```

- [ ] **Step 4: Run all tests**

```bash
flutter test
```
Expected: All tests PASS

- [ ] **Step 5: Final commit**

```bash
git add . && git commit -m "feat(orders,polish): order history, complete screen, offline banner"
```
