# Car-Bro Worker App Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the Car-bro Flutter worker app — the washer-facing app for receiving job requests, completing washes, tracking earnings, and communicating with clients and admin.

**Architecture:** Flutter with Riverpod for state management, Repository pattern, GoRouter for navigation. Feature-first folder structure. Visually distinct from the client app (green/teal theme).

**Tech Stack:** Flutter 3.x, Dart, flutter_riverpod + riverpod_annotation, go_router, dio, stomp_dart_client (WebSocket), google_maps_flutter, firebase_messaging, flutter_secure_storage, image_picker, file_picker, geolocator, url_launcher, connectivity_plus, intl

---

## Project Structure

```
worker-app/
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
      theme/app_theme.dart        ← green/teal: primary #2E7D32, accent #00ACC1
      widgets/
        app_button.dart
        loading_overlay.dart
        error_snackbar.dart
        offline_banner.dart
    features/
      auth/
        data/
          auth_remote_data_source.dart
          auth_repository.dart
          models/token_pair_model.dart
        presentation/
          providers/auth_provider.dart
          screens/
            registration_screen.dart
            pending_approval_screen.dart
            login_screen.dart
            otp_screen.dart
      home/
        presentation/
          providers/home_provider.dart
          screens/home_screen.dart
          widgets/
            online_toggle.dart
            daily_stats_card.dart
            active_order_card.dart
      availability/
        data/availability_repository.dart
        presentation/
          providers/availability_provider.dart
          screens/auto_offlined_screen.dart
      requests/
        data/
          request_websocket_service.dart
          models/incoming_request_model.dart
        presentation/
          providers/request_provider.dart
          screens/incoming_request_screen.dart
          widgets/
            countdown_timer.dart
            client_info_card.dart
      active_order/
        data/
          order_repository.dart
          evidence_upload_repository.dart
          models/active_order_model.dart
        presentation/
          providers/active_order_provider.dart
          screens/
            active_order_screen.dart
            evidence_upload_screen.dart
          widgets/
            order_status_bar.dart
            evidence_preview_grid.dart
      chat/
        data/
          chat_repository.dart
          chat_websocket_service.dart
          models/message_model.dart
        presentation/
          providers/chat_provider.dart
          screens/chat_screen.dart
          widgets/
            message_bubble.dart
            chat_input.dart
      earnings/
        data/
          earnings_repository.dart
          models/earnings_model.dart
        presentation/
          providers/earnings_provider.dart
          screens/earnings_screen.dart
          widgets/
            period_toggle.dart
            earnings_summary_card.dart
            job_earnings_list.dart
      orders/
        data/order_history_repository.dart
        presentation/
          providers/order_history_provider.dart
          screens/
            order_history_screen.dart
            order_detail_screen.dart
      reviews/
        data/review_repository.dart
        presentation/
          providers/review_provider.dart
          screens/rate_client_screen.dart
          widgets/star_rating_widget.dart
      profile/
        presentation/
          providers/profile_provider.dart
          screens/profile_screen.dart
      location/
        location_service.dart
        location_websocket_sender.dart
  test/
    features/
      auth/auth_repository_test.dart
      requests/countdown_timer_test.dart
      active_order/evidence_upload_test.dart
      earnings/earnings_provider_test.dart
  pubspec.yaml
```

---

## Task 1: Project Bootstrap

**Files:**
- Create: `pubspec.yaml`
- Create: `lib/core/theme/app_theme.dart`
- Create: `lib/main.dart`

- [ ] **Step 1: Create Flutter project**

```bash
flutter create worker_app --org com.carbro --platforms ios,android
cd worker_app
```

- [ ] **Step 2: Write pubspec.yaml**

```yaml
name: worker_app
description: Car-bro worker app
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
  file_picker: ^8.0.7
  geolocator: ^12.0.0
  url_launcher: ^6.3.0
  connectivity_plus: ^6.0.3
  intl: ^0.19.0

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

- [ ] **Step 3: Write app_theme.dart (green/teal — distinct from client app)**

```dart
import 'package:flutter/material.dart';

class AppTheme {
  // Green/teal palette — visually distinct from client app's blue
  static const Color primary = Color(0xFF2E7D32);
  static const Color accent = Color(0xFF00ACC1);
  static const Color background = Color(0xFFF1F8F1);
  static const Color surface = Colors.white;
  static const Color error = Color(0xFFE53935);
  static const Color success = Color(0xFF43A047);
  static const Color warning = Color(0xFFF57C00);
  static const Color textPrimary = Color(0xFF1A2E1A);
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
      border: OutlineInputBorder(borderRadius: BorderRadius.circular(12)),
      contentPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 14),
    ),
    switchTheme: SwitchThemeData(
      thumbColor: MaterialStateProperty.resolveWith((s) =>
          s.contains(MaterialState.selected) ? primary : Colors.grey),
      trackColor: MaterialStateProperty.resolveWith((s) =>
          s.contains(MaterialState.selected) ? primary.withOpacity(0.5) : Colors.grey.shade300),
    ),
  );
}
```

- [ ] **Step 4: Write main.dart**

```dart
import 'package:firebase_core/firebase_core.dart';
import 'package:firebase_messaging/firebase_messaging.dart';
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'app.dart';

@pragma('vm:entry-point')
Future<void> _bgHandler(RemoteMessage message) async {
  await Firebase.initializeApp();
}

void main() async {
  WidgetsFlutterBinding.ensureInitialized();
  await Firebase.initializeApp();
  FirebaseMessaging.onBackgroundMessage(_bgHandler);
  await FirebaseMessaging.instance.requestPermission();
  runApp(const ProviderScope(child: CarBroWorkerApp()));
}
```

- [ ] **Step 5: Verify project runs**

Run: `flutter run`
Expected: Default Flutter app launches with green theme visible

- [ ] **Step 6: Commit**

```bash
git add . && git commit -m "chore: bootstrap Flutter worker app with green theme"
```

---

## Task 2: Core Network + Auth

**Files:**
- Create: `lib/core/network/{api_endpoints,dio_client,network_exception}.dart`
- Create: `lib/core/storage/secure_storage.dart`
- Create: `lib/features/auth/data/{auth_remote_data_source,auth_repository}.dart`
- Create: `lib/features/auth/presentation/providers/auth_provider.dart`
- Test: `test/features/auth/auth_repository_test.dart`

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

  // Worker profile
  static const String workerRegister = '/api/workers/register';
  static const String workerStatus = '/api/workers/me/status';
  static const String workerLocation = '/api/workers/me/location';
  static const String workerReactivate = '/api/workers/me/reactivate';

  // Orders
  static String orderStatus(String id) => '/api/orders/$id/status';
  static String orderCancel(String id) => '/api/orders/$id/cancel';
  static String orderEvidenceUploadUrl(String id) => '/api/orders/$id/evidence/upload-url';
  static String orderEvidence(String id) => '/api/orders/$id/evidence';

  // Reviews
  static const String reviews = '/api/reviews';

  // Chat
  static String orderChatMessages(String orderId) => '/api/chats/order/$orderId/messages';
  static const String adminChat = '/api/chats/admin';
  static const String adminChatMessages = '/api/chats/admin/messages';

  // Earnings
  static const String earnings = '/api/workers/me/earnings';

  // Notifications
  static const String notifications = '/api/notifications';
}
```

- [ ] **Step 2: Write DioClient (same pattern as client app)**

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

  Future<void> _addAuthHeader(RequestOptions opts, RequestInterceptorHandler h) async {
    final token = await _storage.readAccessToken();
    if (token != null) opts.headers['Authorization'] = 'Bearer $token';
    h.next(opts);
  }

  Future<void> _handleError(DioException error, ErrorInterceptorHandler h) async {
    if (error.response?.statusCode == 401) {
      final refreshed = await _tryRefresh();
      if (refreshed) {
        final token = await _storage.readAccessToken();
        error.requestOptions.headers['Authorization'] = 'Bearer $token';
        final retry = await _dio.fetch(error.requestOptions);
        h.resolve(retry);
        return;
      }
      await _storage.clearTokens();
    }
    h.next(error);
  }

  Future<bool> _tryRefresh() async {
    final rt = await _storage.readRefreshToken();
    if (rt == null) return false;
    try {
      final resp = await Dio(BaseOptions(baseUrl: ApiEndpoints.baseUrl))
          .post(ApiEndpoints.refreshToken, data: {'refreshToken': rt});
      final data = resp.data['data'];
      await _storage.saveTokens(data['accessToken'], data['refreshToken']);
      return true;
    } catch (_) { return false; }
  }

  Future<T> get<T>(String path, {Map<String, dynamic>? q}) async {
    try { return (await _dio.get(path, queryParameters: q)).data['data'] as T; }
    on DioException catch (e) { throw _map(e); }
  }

  Future<T> post<T>(String path, {dynamic data}) async {
    try { return (await _dio.post(path, data: data)).data['data'] as T; }
    on DioException catch (e) { throw _map(e); }
  }

  Future<T> patch<T>(String path, {dynamic data}) async {
    try { return (await _dio.patch(path, data: data)).data['data'] as T; }
    on DioException catch (e) { throw _map(e); }
  }

  NetworkException _map(DioException e) => e.response != null
      ? NetworkException.fromResponse(e.response!.statusCode!, e.response!.data)
      : NetworkException(e.message ?? 'Network error');
}
```

- [ ] **Step 3: Write auth_repository.dart and auth_provider.dart**

```dart
// auth_repository.dart
import '../data/auth_remote_data_source.dart';
import '../../../../core/storage/secure_storage.dart';

class AuthRepository {
  final AuthRemoteDataSource _source;
  final SecureStorage _storage;
  AuthRepository(this._source, this._storage);

  Future<void> sendOtp(String phone) => _source.sendOtp(phone);

  Future<String> verifyOtp(String phone, String code, String role) async {
    final tokens = await _source.verifyOtp(phone, code, role);
    await _storage.saveTokens(tokens.accessToken, tokens.refreshToken);
    return tokens.accessToken;
  }

  Future<void> submitRegistration(String phone, String idPhotoUrl) =>
      _source.submitRegistration(phone, idPhotoUrl);

  Future<void> signOut() => _storage.clearTokens();
}
```

```dart
// auth_provider.dart
import 'package:flutter_riverpod/flutter_riverpod.dart';

enum WorkerAuthStatus { unauthenticated, loading, pendingApproval, active, suspended }

final workerAuthStatusProvider = StateProvider<WorkerAuthStatus>(
    (_) => WorkerAuthStatus.unauthenticated);

class AuthNotifier extends StateNotifier<AsyncValue<void>> {
  final AuthRepository _repository;
  final Ref _ref;

  AuthNotifier(this._repository, this._ref) : super(const AsyncData(null));

  Future<void> sendOtp(String phone) async {
    state = const AsyncLoading();
    state = await AsyncValue.guard(() => _repository.sendOtp(phone));
  }

  Future<void> verifyOtp(String phone, String code, String role) async {
    state = const AsyncLoading();
    final result = await AsyncValue.guard(
        () => _repository.verifyOtp(phone, code, role));
    state = result;
    if (result is AsyncData) {
      // In production: decode JWT to get worker status
      // For now, default to active
      _ref.read(workerAuthStatusProvider.notifier).state = WorkerAuthStatus.active;
    }
  }

  Future<void> signOut() async {
    await _repository.signOut();
    _ref.read(workerAuthStatusProvider.notifier).state = WorkerAuthStatus.unauthenticated;
  }
}
```

- [ ] **Step 4: Write failing test**

```dart
// test/features/auth/auth_repository_test.dart
import 'package:flutter_test/flutter_test.dart';
import 'package:mockito/annotations.dart';
import 'package:mockito/mockito.dart';
import 'package:worker_app/features/auth/data/auth_remote_data_source.dart';
import 'package:worker_app/features/auth/data/auth_repository.dart';
import 'package:worker_app/features/auth/data/models/token_pair_model.dart';
import 'package:worker_app/core/storage/secure_storage.dart';

@GenerateMocks([AuthRemoteDataSource, SecureStorage])
import 'auth_repository_test.mocks.dart';

void main() {
  late MockAuthRemoteDataSource mockSource;
  late MockSecureStorage mockStorage;
  late AuthRepository repository;

  setUp(() {
    mockSource = MockAuthRemoteDataSource();
    mockStorage = MockSecureStorage();
    repository = AuthRepository(mockSource, mockStorage);
  });

  test('verifyOtp saves tokens to secure storage', () async {
    when(mockSource.verifyOtp(any, any, any)).thenAnswer((_) async =>
        const TokenPairModel(accessToken: 'acc', refreshToken: 'ref'));
    when(mockStorage.saveTokens(any, any)).thenAnswer((_) async {});

    await repository.verifyOtp('+37491000001', '123456', 'WORKER');
    verify(mockStorage.saveTokens('acc', 'ref')).called(1);
  });

  test('signOut clears tokens', () async {
    when(mockStorage.clearTokens()).thenAnswer((_) async {});
    await repository.signOut();
    verify(mockStorage.clearTokens()).called(1);
  });
}
```

- [ ] **Step 5: Generate mocks and run test**

```bash
flutter pub run build_runner build --delete-conflicting-outputs
flutter test test/features/auth/auth_repository_test.dart
```
Expected: PASS — 2 tests

- [ ] **Step 6: Commit**

```bash
git add . && git commit -m "feat(core,auth): network layer, secure storage, auth repository"
```

---

## Task 3: Auth Screens

**Files:**
- Create: `lib/features/auth/presentation/screens/{registration_screen,pending_approval_screen,login_screen,otp_screen}.dart`
- Create: `lib/core/router/app_router.dart`
- Create: `lib/app.dart`

- [ ] **Step 1: Write registration_screen.dart**

```dart
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:image_picker/image_picker.dart';
import '../providers/auth_provider.dart';
import '../../../../core/theme/app_theme.dart';

class RegistrationScreen extends ConsumerStatefulWidget {
  const RegistrationScreen({super.key});
  @override
  ConsumerState<RegistrationScreen> createState() => _RegistrationScreenState();
}

class _RegistrationScreenState extends ConsumerState<RegistrationScreen> {
  final _nameCtrl = TextEditingController();
  final _phoneCtrl = TextEditingController();
  String? _idPhotoUrl;
  bool _loading = false;

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Become a Car-bro Washer')),
    body: SingleChildScrollView(
      padding: const EdgeInsets.all(24),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          const Text('Full Name', style: TextStyle(fontWeight: FontWeight.w600)),
          const SizedBox(height: 8),
          TextField(controller: _nameCtrl,
              decoration: const InputDecoration(hintText: 'Your full name')),
          const SizedBox(height: 16),
          const Text('Phone Number', style: TextStyle(fontWeight: FontWeight.w600)),
          const SizedBox(height: 8),
          TextField(controller: _phoneCtrl,
              keyboardType: TextInputType.phone,
              decoration: const InputDecoration(hintText: '+374 XX XXX XXX')),
          const SizedBox(height: 16),
          const Text('ID Photo', style: TextStyle(fontWeight: FontWeight.w600)),
          const SizedBox(height: 8),
          GestureDetector(
            onTap: _pickIdPhoto,
            child: Container(
              height: 120,
              decoration: BoxDecoration(
                border: Border.all(color: _idPhotoUrl != null
                    ? AppTheme.success : Colors.grey.shade300, width: 2),
                borderRadius: BorderRadius.circular(12),
                color: Colors.grey.shade50,
              ),
              child: Center(
                child: _idPhotoUrl != null
                    ? Row(mainAxisAlignment: MainAxisAlignment.center, children: [
                        const Icon(Icons.check_circle, color: AppTheme.success),
                        const SizedBox(width: 8),
                        const Text('Photo uploaded', style: TextStyle(color: AppTheme.success)),
                      ])
                    : const Column(mainAxisAlignment: MainAxisAlignment.center, children: [
                        Icon(Icons.add_a_photo_outlined, size: 32, color: Colors.grey),
                        SizedBox(height: 8),
                        Text('Upload ID Photo', style: TextStyle(color: Colors.grey)),
                      ]),
              ),
            ),
          ),
          const SizedBox(height: 32),
          ElevatedButton(
            onPressed: _loading || _idPhotoUrl == null ? null : _submit,
            child: _loading
                ? const CircularProgressIndicator(color: Colors.white)
                : const Text('Submit Application'),
          ),
          const SizedBox(height: 16),
          Center(
            child: TextButton(
              onPressed: () => context.go('/login'),
              child: const Text('Already approved? Log in'),
            ),
          ),
        ],
      ),
    ),
  );

  Future<void> _pickIdPhoto() async {
    final picker = ImagePicker();
    final file = await picker.pickImage(source: ImageSource.gallery);
    if (file != null) {
      // In production: upload to S3 presigned URL
      setState(() => _idPhotoUrl = 'https://s3/id-photo-${DateTime.now().millisecondsSinceEpoch}.jpg');
    }
  }

  Future<void> _submit() async {
    setState(() => _loading = true);
    try {
      await ref.read(authNotifierProvider.notifier).sendOtp(_phoneCtrl.text);
      if (mounted) context.push('/otp', extra: {'phone': _phoneCtrl.text, 'idPhotoUrl': _idPhotoUrl});
    } catch (e) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('$e')));
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }
}
```

- [ ] **Step 2: Write pending_approval_screen.dart**

```dart
import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';

class PendingApprovalScreen extends StatelessWidget {
  const PendingApprovalScreen({super.key});

  @override
  Widget build(BuildContext context) => Scaffold(
    body: SafeArea(
      child: Padding(
        padding: const EdgeInsets.all(32),
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Container(
              width: 80, height: 80,
              decoration: BoxDecoration(
                color: AppTheme.warning.withOpacity(0.15),
                shape: BoxShape.circle,
              ),
              child: const Icon(Icons.hourglass_empty, color: AppTheme.warning, size: 40),
            ),
            const SizedBox(height: 32),
            const Text('Application Under Review',
                style: TextStyle(fontWeight: FontWeight.bold, fontSize: 22),
                textAlign: TextAlign.center),
            const SizedBox(height: 16),
            Text(
              "We're reviewing your application. This usually takes up to 24 hours. "
              "You'll receive a notification once approved.",
              textAlign: TextAlign.center,
              style: TextStyle(color: AppTheme.textSecondary, height: 1.6),
            ),
            const SizedBox(height: 48),
            const Text('Need help?', style: TextStyle(color: AppTheme.textSecondary)),
            TextButton(
              onPressed: () {},
              child: const Text('Contact support'),
            ),
          ],
        ),
      ),
    ),
  );
}
```

- [ ] **Step 3: Write login and OTP screens**

```dart
// login_screen.dart — same OTP-based flow as client app but with WORKER role
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../providers/auth_provider.dart';

class LoginScreen extends ConsumerStatefulWidget {
  const LoginScreen({super.key});
  @override
  ConsumerState<LoginScreen> createState() => _LoginScreenState();
}

class _LoginScreenState extends ConsumerState<LoginScreen> {
  final _phone = TextEditingController();
  bool _loading = false;

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Car-bro Washer')),
    body: Padding(
      padding: const EdgeInsets.all(24),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          const SizedBox(height: 32),
          const Text('Worker Login', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 22)),
          const SizedBox(height: 8),
          Text("Enter your registered phone number",
              style: TextStyle(color: Colors.grey.shade600)),
          const SizedBox(height: 24),
          TextField(controller: _phone, keyboardType: TextInputType.phone,
              decoration: const InputDecoration(hintText: '+374 XX XXX XXX', prefixIcon: Icon(Icons.phone))),
          const SizedBox(height: 24),
          ElevatedButton(
            onPressed: _loading ? null : _send,
            child: _loading ? const CircularProgressIndicator(color: Colors.white)
                : const Text('Send OTP'),
          ),
          const SizedBox(height: 16),
          Center(child: TextButton(
            onPressed: () => context.go('/register'),
            child: const Text('New washer? Apply here'),
          )),
        ],
      ),
    ),
  );

  Future<void> _send() async {
    setState(() => _loading = true);
    try {
      await ref.read(authNotifierProvider.notifier).sendOtp(_phone.text);
      if (mounted) context.push('/otp', extra: _phone.text);
    } catch (e) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('$e')));
    } finally { if (mounted) setState(() => _loading = false); }
  }
}
```

```dart
// otp_screen.dart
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
  final _code = TextEditingController();
  bool _loading = false;

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Verify OTP')),
    body: Padding(
      padding: const EdgeInsets.all(24),
      child: Column(
        children: [
          const SizedBox(height: 32),
          Text('Code sent to ${widget.phone}'),
          const SizedBox(height: 24),
          TextField(controller: _code, keyboardType: TextInputType.number,
              maxLength: 6, decoration: const InputDecoration(hintText: '6-digit code')),
          const SizedBox(height: 24),
          ElevatedButton(
            onPressed: _loading ? null : _verify,
            child: _loading ? const CircularProgressIndicator(color: Colors.white) : const Text('Verify'),
          ),
        ],
      ),
    ),
  );

  Future<void> _verify() async {
    setState(() => _loading = true);
    try {
      await ref.read(authNotifierProvider.notifier)
          .verifyOtp(widget.phone, _code.text, 'WORKER');
      final status = ref.read(workerAuthStatusProvider);
      if (mounted) {
        if (status == WorkerAuthStatus.active) context.go('/home');
        else if (status == WorkerAuthStatus.pendingApproval) context.go('/pending');
        else context.go('/login');
      }
    } catch (e) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('$e')));
    } finally { if (mounted) setState(() => _loading = false); }
  }
}
```

- [ ] **Step 4: Write GoRouter**

```dart
// lib/core/router/app_router.dart
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../../features/auth/presentation/screens/registration_screen.dart';
import '../../features/auth/presentation/screens/pending_approval_screen.dart';
import '../../features/auth/presentation/screens/login_screen.dart';
import '../../features/auth/presentation/screens/otp_screen.dart';
import '../../features/home/presentation/screens/home_screen.dart';
import '../../features/auth/presentation/providers/auth_provider.dart';

final routerProvider = Provider<GoRouter>((ref) => GoRouter(
  initialLocation: '/login',
  routes: [
    GoRoute(path: '/register', builder: (_, __) => const RegistrationScreen()),
    GoRoute(path: '/login', builder: (_, __) => const LoginScreen()),
    GoRoute(path: '/otp', builder: (_, s) => OtpScreen(phone: s.extra as String)),
    GoRoute(path: '/pending', builder: (_, __) => const PendingApprovalScreen()),
    GoRoute(path: '/auto-offlined', builder: (_, __) => const AutoOfflinedScreen()),
    ShellRoute(
      builder: (_, __, child) => WorkerScaffold(child: child),
      routes: [
        GoRoute(path: '/home', builder: (_, __) => const HomeScreen()),
        GoRoute(path: '/earnings', builder: (_, __) => const EarningsScreen()),
        GoRoute(path: '/order-history', builder: (_, __) => const OrderHistoryScreen()),
        GoRoute(path: '/profile', builder: (_, __) => const ProfileScreen()),
      ],
    ),
    GoRoute(path: '/incoming-request', builder: (_, s) => IncomingRequestScreen(
        request: s.extra as IncomingRequestModel)),
    GoRoute(path: '/active-order/:id', builder: (_, s) =>
        ActiveOrderScreen(orderId: s.pathParameters['id']!)),
    GoRoute(path: '/evidence-upload/:id', builder: (_, s) =>
        EvidenceUploadScreen(orderId: s.pathParameters['id']!)),
    GoRoute(path: '/chat/order/:id', builder: (_, s) =>
        ChatScreen(orderId: s.pathParameters['id']!, chatType: ChatType.order)),
    GoRoute(path: '/chat/admin', builder: (_, __) =>
        const ChatScreen(chatType: ChatType.admin)),
    GoRoute(path: '/rate-client/:orderId', builder: (_, s) =>
        RateClientScreen(orderId: s.pathParameters['orderId']!)),
  ],
));
```

- [ ] **Step 5: Commit**

```bash
git add . && git commit -m "feat(auth): registration, pending approval, OTP login screens"
```

---

## Task 4: Home Dashboard

**Files:**
- Create: `lib/features/home/presentation/screens/home_screen.dart`
- Create: `lib/features/home/presentation/providers/home_provider.dart`
- Create: `lib/features/availability/data/availability_repository.dart`
- Create: `lib/features/availability/presentation/screens/auto_offlined_screen.dart`
- Create: `lib/app.dart`

- [ ] **Step 1: Write home_provider.dart**

```dart
import 'package:flutter_riverpod/flutter_riverpod.dart';

class DailyStats {
  final int jobsCompleted;
  final double earnings;
  const DailyStats({required this.jobsCompleted, required this.earnings});
}

final dailyStatsProvider = StateProvider<DailyStats>((ref) =>
    const DailyStats(jobsCompleted: 0, earnings: 0.0));

final isOnlineProvider = StateProvider<bool>((ref) => false);
```

- [ ] **Step 2: Write availability_repository.dart**

```dart
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../../core/network/dio_client.dart';
import '../../../../core/network/api_endpoints.dart';

final availabilityRepositoryProvider =
    Provider((ref) => AvailabilityRepository(ref.watch(dioClientProvider)));

class AvailabilityRepository {
  final DioClient _client;
  AvailabilityRepository(this._client);

  Future<void> setOnline(bool online) =>
      _client.patch(ApiEndpoints.workerStatus, data: {'online': online});

  Future<void> reactivate() =>
      _client.post<dynamic>(ApiEndpoints.workerReactivate);
}
```

- [ ] **Step 3: Write home_screen.dart**

```dart
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:intl/intl.dart';
import '../providers/home_provider.dart';
import '../../availability/data/availability_repository.dart';
import '../../../../core/theme/app_theme.dart';

class HomeScreen extends ConsumerWidget {
  const HomeScreen({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final isOnline = ref.watch(isOnlineProvider);
    final stats = ref.watch(dailyStatsProvider);
    final fmt = NumberFormat('#,##0', 'en_US');

    return Scaffold(
      appBar: AppBar(title: const Text('Car-bro')),
      body: Padding(
        padding: const EdgeInsets.all(24),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            // Online/Offline toggle card
            Card(
              shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(16)),
              elevation: 2,
              child: Padding(
                padding: const EdgeInsets.all(20),
                child: Row(
                  children: [
                    Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(isOnline ? 'You are Online' : 'You are Offline',
                            style: TextStyle(
                              fontWeight: FontWeight.bold, fontSize: 18,
                              color: isOnline ? AppTheme.success : AppTheme.textSecondary,
                            )),
                        Text(isOnline ? 'Accepting requests' : 'Not visible to clients',
                            style: const TextStyle(color: AppTheme.textSecondary)),
                      ],
                    ),
                    const Spacer(),
                    Transform.scale(
                      scale: 1.3,
                      child: Switch(
                        value: isOnline,
                        onChanged: (val) => _toggleOnline(ref, context, val),
                      ),
                    ),
                  ],
                ),
              ),
            ),
            const SizedBox(height: 24),
            // Today's stats
            const Text("Today's Performance",
                style: TextStyle(fontWeight: FontWeight.bold, fontSize: 16)),
            const SizedBox(height: 12),
            Row(
              children: [
                Expanded(child: _StatCard(
                  icon: Icons.check_circle_outline,
                  label: 'Jobs Done',
                  value: '${stats.jobsCompleted}',
                  color: AppTheme.success,
                )),
                const SizedBox(width: 12),
                Expanded(child: _StatCard(
                  icon: Icons.account_balance_wallet_outlined,
                  label: 'Earned',
                  value: '${fmt.format(stats.earnings)} AMD',
                  color: AppTheme.accent,
                )),
              ],
            ),
          ],
        ),
      ),
    );
  }

  Future<void> _toggleOnline(WidgetRef ref, BuildContext context, bool val) async {
    if (val) {
      final confirmed = await showDialog<bool>(
        context: context,
        builder: (_) => AlertDialog(
          title: const Text('Go Online?'),
          content: const Text('You will start receiving wash requests.'),
          actions: [
            TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancel')),
            ElevatedButton(onPressed: () => Navigator.pop(context, true), child: const Text('Go Online')),
          ],
        ),
      );
      if (confirmed != true) return;
    }
    try {
      await ref.read(availabilityRepositoryProvider).setOnline(val);
      ref.read(isOnlineProvider.notifier).state = val;
    } catch (e) {
      if (context.mounted) ScaffoldMessenger.of(context)
          .showSnackBar(SnackBar(content: Text('$e')));
    }
  }
}

class _StatCard extends StatelessWidget {
  final IconData icon;
  final String label;
  final String value;
  final Color color;
  const _StatCard({required this.icon, required this.label,
      required this.value, required this.color});

  @override
  Widget build(BuildContext context) => Container(
    padding: const EdgeInsets.all(16),
    decoration: BoxDecoration(
      color: color.withOpacity(0.1),
      borderRadius: BorderRadius.circular(12),
    ),
    child: Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Icon(icon, color: color),
        const SizedBox(height: 8),
        Text(value, style: TextStyle(fontWeight: FontWeight.bold, fontSize: 16, color: color)),
        Text(label, style: TextStyle(color: color.withOpacity(0.8), fontSize: 12)),
      ],
    ),
  );
}
```

- [ ] **Step 4: Write auto_offlined_screen.dart**

```dart
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../../availability/data/availability_repository.dart';
import '../../../home/presentation/providers/home_provider.dart';
import '../../../../core/theme/app_theme.dart';

class AutoOfflinedScreen extends ConsumerStatefulWidget {
  const AutoOfflinedScreen({super.key});
  @override
  ConsumerState<AutoOfflinedScreen> createState() => _State();
}

class _State extends ConsumerState<AutoOfflinedScreen> {
  bool _loading = false;

  @override
  Widget build(BuildContext context) => Scaffold(
    body: SafeArea(
      child: Padding(
        padding: const EdgeInsets.all(32),
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Container(
              width: 80, height: 80,
              decoration: BoxDecoration(
                  color: AppTheme.warning.withOpacity(0.1), shape: BoxShape.circle),
              child: const Icon(Icons.wifi_off, color: AppTheme.warning, size: 40),
            ),
            const SizedBox(height: 24),
            const Text('You were marked offline',
                style: TextStyle(fontWeight: FontWeight.bold, fontSize: 22),
                textAlign: TextAlign.center),
            const SizedBox(height: 12),
            Text(
              'You missed 2 consecutive requests without responding. '
              'Tap below when you\'re ready to go back online.',
              textAlign: TextAlign.center,
              style: TextStyle(color: AppTheme.textSecondary, height: 1.5),
            ),
            const SizedBox(height: 48),
            ElevatedButton(
              onPressed: _loading ? null : _reactivate,
              child: _loading
                  ? const CircularProgressIndicator(color: Colors.white)
                  : const Text("I'm Back & Ready"),
            ),
          ],
        ),
      ),
    ),
  );

  Future<void> _reactivate() async {
    setState(() => _loading = true);
    try {
      await ref.read(availabilityRepositoryProvider).reactivate();
      ref.read(isOnlineProvider.notifier).state = true;
      if (mounted) context.go('/home');
    } catch (e) {
      if (mounted) ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text('$e')));
    } finally { if (mounted) setState(() => _loading = false); }
  }
}
```

- [ ] **Step 5: Commit**

```bash
git add . && git commit -m "feat(home): dashboard with online/offline toggle, stats, auto-offlined screen"
```

---

## Task 5: Location Service

**Files:**
- Create: `lib/features/location/location_service.dart`
- Create: `lib/features/location/location_websocket_sender.dart`

- [ ] **Step 1: Write location_service.dart**

```dart
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:geolocator/geolocator.dart';

final locationServiceProvider = Provider<LocationService>((ref) => LocationService());

class LocationService {
  Stream<Position>? _stream;

  Future<bool> requestPermission() async {
    var perm = await Geolocator.checkPermission();
    if (perm == LocationPermission.denied) {
      perm = await Geolocator.requestPermission();
    }
    return perm == LocationPermission.always ||
           perm == LocationPermission.whileInUse;
  }

  Stream<Position> startTracking() {
    _stream = Geolocator.getPositionStream(
      locationSettings: const LocationSettings(
        accuracy: LocationAccuracy.high,
        distanceFilter: 10, // meters
      ),
    );
    return _stream!;
  }

  void stopTracking() { _stream = null; }
}
```

- [ ] **Step 2: Write location_websocket_sender.dart**

```dart
import 'dart:async';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:geolocator/geolocator.dart';
import 'package:stomp_dart_client/stomp_dart_client.dart';
import 'location_service.dart';
import '../../../../core/storage/secure_storage.dart';
import '../../../../core/network/api_endpoints.dart';

final locationSenderProvider = Provider<LocationWebSocketSender>(
    (ref) => LocationWebSocketSender(ref.watch(locationServiceProvider)));

class LocationWebSocketSender {
  final LocationService _locationService;
  StompClient? _stompClient;
  StreamSubscription<Position>? _subscription;

  LocationWebSocketSender(this._locationService);

  Future<void> start(String workerId) async {
    final token = await SecureStorage().readAccessToken();
    _stompClient = StompClient(
      config: StompConfig.SockJS(
        url: '${ApiEndpoints.baseUrl}/ws',
        onConnect: (frame) => _beginStreaming(),
        stompConnectHeaders: {'Authorization': 'Bearer $token'},
        webSocketConnectHeaders: {'Authorization': 'Bearer $token'},
      ),
    );
    _stompClient!.activate();
  }

  void _beginStreaming() {
    _subscription = _locationService.startTracking().listen((position) {
      _stompClient?.send(
        destination: '/app/worker/location',
        body: '{"lat": ${position.latitude}, "lng": ${position.longitude}}',
      );
    });
  }

  void stop() {
    _subscription?.cancel();
    _locationService.stopTracking();
    _stompClient?.deactivate();
  }
}
```

- [ ] **Step 3: Commit**

```bash
git add . && git commit -m "feat(location): GPS tracking service with WebSocket sender"
```

---

## Task 6: Incoming Request Screen

**Files:**
- Create: `lib/features/requests/data/models/incoming_request_model.dart`
- Create: `lib/features/requests/data/request_websocket_service.dart`
- Create: `lib/features/requests/presentation/screens/incoming_request_screen.dart`
- Create: `lib/features/requests/presentation/widgets/countdown_timer.dart`
- Test: `test/features/requests/countdown_timer_test.dart`

- [ ] **Step 1: Write incoming_request_model.dart**

```dart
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
    required this.orderId, required this.serviceName,
    required this.orderValueAmd, required this.clientRatingAverage,
    required this.clientRatingCount, required this.distanceKm,
    required this.etaMinutes, required this.clientLat,
    required this.clientLng, required this.clientAddress,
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
```

- [ ] **Step 2: Write failing CountdownTimer widget test**

```dart
// test/features/requests/countdown_timer_test.dart
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:worker_app/features/requests/presentation/widgets/countdown_timer.dart';

void main() {
  testWidgets('CountdownTimer shows initial seconds', (tester) async {
    await tester.pumpWidget(MaterialApp(
      home: CountdownTimer(seconds: 60, onExpired: () {}),
    ));
    expect(find.textContaining('60'), findsOneWidget);
  });

  testWidgets('CountdownTimer counts down after 1 second', (tester) async {
    await tester.pumpWidget(MaterialApp(
      home: CountdownTimer(seconds: 60, onExpired: () {}),
    ));
    await tester.pump(const Duration(seconds: 1));
    expect(find.textContaining('59'), findsOneWidget);
  });

  testWidgets('CountdownTimer calls onExpired when reaches zero', (tester) async {
    bool expired = false;
    await tester.pumpWidget(MaterialApp(
      home: CountdownTimer(seconds: 2, onExpired: () => expired = true),
    ));
    await tester.pump(const Duration(seconds: 3));
    expect(expired, isTrue);
  });
}
```

- [ ] **Step 3: Run to verify failure**

Run: `flutter test test/features/requests/countdown_timer_test.dart`
Expected: FAIL — CountdownTimer not found

- [ ] **Step 4: Implement countdown_timer.dart**

```dart
import 'dart:async';
import 'package:flutter/material.dart';
import '../../../../core/theme/app_theme.dart';

class CountdownTimer extends StatefulWidget {
  final int seconds;
  final VoidCallback onExpired;
  const CountdownTimer({super.key, required this.seconds, required this.onExpired});

  @override
  State<CountdownTimer> createState() => _CountdownTimerState();
}

class _CountdownTimerState extends State<CountdownTimer> {
  late int _remaining;
  Timer? _timer;

  @override
  void initState() {
    super.initState();
    _remaining = widget.seconds;
    _timer = Timer.periodic(const Duration(seconds: 1), (t) {
      if (!mounted) { t.cancel(); return; }
      setState(() => _remaining--);
      if (_remaining <= 0) {
        t.cancel();
        widget.onExpired();
      }
    });
  }

  @override
  void dispose() { _timer?.cancel(); super.dispose(); }

  @override
  Widget build(BuildContext context) {
    final pct = _remaining / widget.seconds;
    return Stack(
      alignment: Alignment.center,
      children: [
        SizedBox(
          width: 72, height: 72,
          child: CircularProgressIndicator(
            value: pct,
            strokeWidth: 6,
            backgroundColor: Colors.grey.shade200,
            color: _remaining > 15 ? AppTheme.primary : AppTheme.error,
          ),
        ),
        Text('$_remaining',
            style: TextStyle(
              fontWeight: FontWeight.bold, fontSize: 20,
              color: _remaining > 15 ? AppTheme.textPrimary : AppTheme.error,
            )),
      ],
    );
  }
}
```

- [ ] **Step 5: Run to verify pass**

Run: `flutter test test/features/requests/countdown_timer_test.dart`
Expected: PASS — 3 tests

- [ ] **Step 6: Write incoming_request_screen.dart**

```dart
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:intl/intl.dart';
import '../data/models/incoming_request_model.dart';
import '../widgets/countdown_timer.dart';
import '../../../../core/theme/app_theme.dart';

class IncomingRequestScreen extends ConsumerWidget {
  final IncomingRequestModel request;
  const IncomingRequestScreen({super.key, required this.request});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final fmt = NumberFormat('#,##0', 'en_US');

    return Scaffold(
      backgroundColor: Colors.black.withOpacity(0.85),
      body: SafeArea(
        child: Padding(
          padding: const EdgeInsets.all(20),
          child: Column(
            children: [
              const Text('New Wash Request',
                  style: TextStyle(color: Colors.white, fontWeight: FontWeight.bold,
                      fontSize: 22)),
              const SizedBox(height: 16),
              // Map placeholder
              Container(
                height: 160,
                decoration: BoxDecoration(
                  color: Colors.grey.shade800,
                  borderRadius: BorderRadius.circular(16),
                ),
                child: Center(
                  child: Column(
                    mainAxisAlignment: MainAxisAlignment.center,
                    children: [
                      const Icon(Icons.location_on, color: Colors.redAccent, size: 32),
                      const SizedBox(height: 4),
                      Text(request.clientAddress,
                          style: const TextStyle(color: Colors.white70, fontSize: 12),
                          textAlign: TextAlign.center),
                    ],
                  ),
                ),
              ),
              const SizedBox(height: 16),
              // Request details card
              Container(
                padding: const EdgeInsets.all(16),
                decoration: BoxDecoration(
                  color: Colors.white.withOpacity(0.1),
                  borderRadius: BorderRadius.circular(16),
                ),
                child: Column(
                  children: [
                    _DetailRow(label: 'Service', value: request.serviceName, color: Colors.white),
                    _DetailRow(
                        label: 'Value',
                        value: '${fmt.format(request.orderValueAmd)} AMD',
                        color: AppTheme.accent),
                    _DetailRow(
                        label: 'Client Rating',
                        value: '${request.clientRatingAverage}★ (${request.clientRatingCount} reviews)',
                        color: Colors.amber),
                    _DetailRow(
                        label: 'Distance',
                        value: '${request.distanceKm} km • ~${request.etaMinutes} min',
                        color: Colors.white70),
                  ],
                ),
              ),
              const Spacer(),
              // Timer
              CountdownTimer(
                seconds: 60,
                onExpired: () => context.pop(),
              ),
              const SizedBox(height: 24),
              // Action buttons
              Row(
                children: [
                  Expanded(
                    child: OutlinedButton(
                      onPressed: () => context.pop(),
                      style: OutlinedButton.styleFrom(
                        foregroundColor: Colors.redAccent,
                        side: const BorderSide(color: Colors.redAccent),
                        minimumSize: const Size(0, 52),
                        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
                      ),
                      child: const Text('DECLINE', style: TextStyle(fontWeight: FontWeight.bold)),
                    ),
                  ),
                  const SizedBox(width: 16),
                  Expanded(
                    child: ElevatedButton(
                      onPressed: () =>
                          context.go('/active-order/${request.orderId}'),
                      style: ElevatedButton.styleFrom(
                        backgroundColor: AppTheme.success,
                        minimumSize: const Size(0, 52),
                        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
                      ),
                      child: const Text('ACCEPT',
                          style: TextStyle(fontWeight: FontWeight.bold, fontSize: 16)),
                    ),
                  ),
                ],
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _DetailRow extends StatelessWidget {
  final String label;
  final String value;
  final Color color;
  const _DetailRow({required this.label, required this.value, required this.color});

  @override
  Widget build(BuildContext context) => Padding(
    padding: const EdgeInsets.symmetric(vertical: 6),
    child: Row(
      mainAxisAlignment: MainAxisAlignment.spaceBetween,
      children: [
        Text(label, style: const TextStyle(color: Colors.white54, fontSize: 13)),
        Text(value, style: TextStyle(color: color, fontWeight: FontWeight.w600)),
      ],
    ),
  );
}
```

- [ ] **Step 7: Commit**

```bash
git add . && git commit -m "feat(requests): incoming request screen with 60s countdown timer"
```

---

## Task 7: Active Order + Evidence Upload

**Files:**
- Create: `lib/features/active_order/data/models/active_order_model.dart`
- Create: `lib/features/active_order/data/order_repository.dart`
- Create: `lib/features/active_order/data/evidence_upload_repository.dart`
- Create: `lib/features/active_order/presentation/screens/{active_order_screen,evidence_upload_screen}.dart`
- Test: `test/features/active_order/evidence_upload_test.dart`

- [ ] **Step 1: Write evidence_upload_repository.dart**

```dart
import 'dart:io';
import 'package:dio/dio.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../../core/network/dio_client.dart';
import '../../../../core/network/api_endpoints.dart';

final evidenceUploadRepositoryProvider =
    Provider((ref) => EvidenceUploadRepository(ref.watch(dioClientProvider)));

class EvidenceUploadRepository {
  final DioClient _client;
  EvidenceUploadRepository(this._client);

  Future<String> getUploadUrl(String orderId, String filename) async {
    final data = await _client.post<Map<String, dynamic>>(
        ApiEndpoints.orderEvidenceUploadUrl(orderId),
        data: {'filename': filename});
    return data['uploadUrl'] as String;
  }

  Future<void> uploadFile(String presignedUrl, File file) async {
    await Dio().put(presignedUrl,
        data: file.openRead(),
        options: Options(headers: {'Content-Length': await file.length()}));
  }

  Future<void> registerEvidenceUrl(String orderId, String fileUrl) =>
      _client.post(ApiEndpoints.orderEvidence(orderId), data: {'url': fileUrl});
}
```

- [ ] **Step 2: Write failing test**

```dart
// test/features/active_order/evidence_upload_test.dart
import 'package:flutter_test/flutter_test.dart';
import 'package:mockito/annotations.dart';
import 'package:mockito/mockito.dart';
import 'package:worker_app/core/network/dio_client.dart';
import 'package:worker_app/features/active_order/data/evidence_upload_repository.dart';

@GenerateMocks([DioClient])
import 'evidence_upload_test.mocks.dart';

void main() {
  late MockDioClient mockClient;
  late EvidenceUploadRepository repository;

  setUp(() {
    mockClient = MockDioClient();
    repository = EvidenceUploadRepository(mockClient);
  });

  test('getUploadUrl calls correct endpoint', () async {
    when(mockClient.post<Map<String, dynamic>>(any, data: anyNamed('data')))
        .thenAnswer((_) async => {'uploadUrl': 'https://s3.presigned.url/file.jpg'});

    final url = await repository.getUploadUrl('order1', 'photo.jpg');
    expect(url, 'https://s3.presigned.url/file.jpg');
    verify(mockClient.post<Map<String, dynamic>>(
        '/api/orders/order1/evidence/upload-url',
        data: {'filename': 'photo.jpg'})).called(1);
  });

  test('registerEvidenceUrl posts to correct endpoint', () async {
    when(mockClient.post(any, data: anyNamed('data'))).thenAnswer((_) async => null);

    await repository.registerEvidenceUrl('order1', 'https://s3/photo.jpg');
    verify(mockClient.post('/api/orders/order1/evidence',
        data: {'url': 'https://s3/photo.jpg'})).called(1);
  });
}
```

- [ ] **Step 3: Generate mocks and run test**

```bash
flutter pub run build_runner build --delete-conflicting-outputs
flutter test test/features/active_order/evidence_upload_test.dart
```
Expected: PASS — 2 tests

- [ ] **Step 4: Write active_order_screen.dart**

```dart
import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:url_launcher/url_launcher.dart';
import '../../../../core/theme/app_theme.dart';

class ActiveOrderScreen extends StatelessWidget {
  final String orderId;
  const ActiveOrderScreen({super.key, required this.orderId});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Active Order'),
        actions: [
          IconButton(
            icon: const Icon(Icons.chat_bubble_outline),
            onPressed: () => context.push('/chat/order/$orderId'),
          ),
        ],
      ),
      body: Column(
        children: [
          // Map placeholder
          Container(
            height: 200,
            color: Colors.grey.shade200,
            child: Center(
              child: Column(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  const Icon(Icons.map, size: 48, color: Colors.grey),
                  const Text('Navigation Map', style: TextStyle(color: Colors.grey)),
                  TextButton.icon(
                    icon: const Icon(Icons.directions),
                    label: const Text('Open in Maps'),
                    onPressed: () => launchUrl(
                        Uri.parse('https://maps.google.com/?q=40.1872,44.5152')),
                  ),
                ],
              ),
            ),
          ),
          Expanded(
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  // Client info
                  Card(
                    shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
                    child: ListTile(
                      leading: const CircleAvatar(
                          backgroundColor: AppTheme.primary,
                          child: Text('A', style: TextStyle(color: Colors.white))),
                      title: const Text('Ani P.',
                          style: TextStyle(fontWeight: FontWeight.bold)),
                      subtitle: const Text('Abovyan St. 15, Yerevan'),
                      trailing: IconButton(
                        icon: const Icon(Icons.phone, color: AppTheme.primary),
                        onPressed: () => launchUrl(Uri.parse('tel:+37477123456')),
                      ),
                    ),
                  ),
                  const SizedBox(height: 16),
                  // Status bar
                  _OrderStatusBar(currentStatus: 'EN_ROUTE'),
                  const Spacer(),
                  ElevatedButton(
                    onPressed: () => context.push('/evidence-upload/$orderId'),
                    child: const Text('Start Wash → Upload Evidence → Complete'),
                  ),
                ],
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _OrderStatusBar extends StatelessWidget {
  final String currentStatus;
  const _OrderStatusBar({required this.currentStatus});

  @override
  Widget build(BuildContext context) {
    final steps = ['ASSIGNED', 'EN_ROUTE', 'IN_PROGRESS', 'COMPLETED'];
    final idx = steps.indexOf(currentStatus);
    return Row(
      children: steps.asMap().entries.map((e) {
        final done = e.key <= idx;
        return Expanded(
          child: Column(
            children: [
              Container(
                width: 28, height: 28,
                decoration: BoxDecoration(
                  color: done ? AppTheme.success : Colors.grey.shade200,
                  shape: BoxShape.circle,
                ),
                child: done
                    ? const Icon(Icons.check, color: Colors.white, size: 16)
                    : null,
              ),
              const SizedBox(height: 4),
              Text(e.value.replaceAll('_', ' '),
                  style: TextStyle(fontSize: 9,
                      color: done ? AppTheme.success : Colors.grey,
                      fontWeight: done ? FontWeight.bold : FontWeight.normal),
                  textAlign: TextAlign.center),
            ],
          ),
        );
      }).toList(),
    );
  }
}
```

- [ ] **Step 5: Write evidence_upload_screen.dart**

```dart
import 'dart:io';
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'package:image_picker/image_picker.dart';
import '../data/evidence_upload_repository.dart';
import '../../../../core/theme/app_theme.dart';

final _evidenceUrlsProvider =
    StateProvider.autoDispose<List<String>>((ref) => []);

class EvidenceUploadScreen extends ConsumerStatefulWidget {
  final String orderId;
  const EvidenceUploadScreen({super.key, required this.orderId});
  @override
  ConsumerState<EvidenceUploadScreen> createState() => _State();
}

class _State extends ConsumerState<EvidenceUploadScreen> {
  bool _uploading = false;
  bool _completing = false;

  @override
  Widget build(BuildContext context) {
    final urls = ref.watch(_evidenceUrlsProvider);
    final hasEvidence = urls.isNotEmpty;

    return Scaffold(
      appBar: AppBar(title: const Text('Upload Evidence')),
      body: Padding(
        padding: const EdgeInsets.all(24),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            const Text('Upload Completion Evidence',
                style: TextStyle(fontWeight: FontWeight.bold, fontSize: 18)),
            const SizedBox(height: 4),
            Text('Required before completing the order',
                style: TextStyle(color: AppTheme.textSecondary)),
            const SizedBox(height: 24),
            // Upload area
            GestureDetector(
              onTap: _uploading ? null : _pickFile,
              child: Container(
                height: 120,
                decoration: BoxDecoration(
                  border: Border.all(
                    color: hasEvidence ? AppTheme.success : Colors.grey.shade300,
                    width: 2,
                  ),
                  borderRadius: BorderRadius.circular(12),
                  color: Colors.grey.shade50,
                ),
                child: _uploading
                    ? const Center(child: CircularProgressIndicator())
                    : const Center(
                        child: Column(
                          mainAxisAlignment: MainAxisAlignment.center,
                          children: [
                            Icon(Icons.camera_alt_outlined, size: 36, color: Colors.grey),
                            SizedBox(height: 8),
                            Text('Take Photo or Upload Video',
                                style: TextStyle(color: Colors.grey)),
                          ],
                        ),
                      ),
              ),
            ),
            const SizedBox(height: 16),
            // Evidence previews
            if (urls.isNotEmpty) ...[
              Text('${urls.length} file(s) uploaded',
                  style: const TextStyle(color: AppTheme.success, fontWeight: FontWeight.w600)),
              const SizedBox(height: 8),
              Wrap(
                spacing: 8,
                children: urls.map((_) => Container(
                  width: 72, height: 72,
                  decoration: BoxDecoration(
                    color: AppTheme.success.withOpacity(0.1),
                    borderRadius: BorderRadius.circular(8),
                    border: Border.all(color: AppTheme.success.withOpacity(0.3)),
                  ),
                  child: const Icon(Icons.check_circle_outline,
                      color: AppTheme.success, size: 32),
                )).toList(),
              ),
            ],
            const Spacer(),
            ElevatedButton(
              onPressed: hasEvidence && !_completing ? _completeOrder : null,
              style: ElevatedButton.styleFrom(
                backgroundColor: hasEvidence ? AppTheme.success : Colors.grey.shade300,
              ),
              child: _completing
                  ? const CircularProgressIndicator(color: Colors.white)
                  : Text(
                      hasEvidence ? 'Complete Wash' : 'Upload evidence first',
                      style: TextStyle(
                          color: hasEvidence ? Colors.white : Colors.grey.shade600),
                    ),
            ),
          ],
        ),
      ),
    );
  }

  Future<void> _pickFile() async {
    final picker = ImagePicker();
    final file = await picker.pickImage(source: ImageSource.camera);
    if (file == null) return;
    setState(() => _uploading = true);
    try {
      final repo = ref.read(evidenceUploadRepositoryProvider);
      final filename = 'evidence-${DateTime.now().millisecondsSinceEpoch}.jpg';
      final uploadUrl = await repo.getUploadUrl(widget.orderId, filename);
      await repo.uploadFile(uploadUrl, File(file.path));
      // The stored URL (without query params)
      final storedUrl = uploadUrl.split('?').first;
      await repo.registerEvidenceUrl(widget.orderId, storedUrl);
      ref.read(_evidenceUrlsProvider.notifier).state = [
        ...ref.read(_evidenceUrlsProvider), storedUrl
      ];
    } catch (e) {
      if (mounted) ScaffoldMessenger.of(context)
          .showSnackBar(SnackBar(content: Text('Upload failed: $e')));
    } finally { if (mounted) setState(() => _uploading = false); }
  }

  Future<void> _completeOrder() async {
    setState(() => _completing = true);
    try {
      await ref.read(dioClientProvider).patch(
          '/api/orders/${widget.orderId}/status',
          data: {'status': 'COMPLETED'});
      if (mounted) context.go('/rate-client/${widget.orderId}');
    } catch (e) {
      if (mounted) ScaffoldMessenger.of(context)
          .showSnackBar(SnackBar(content: Text('$e')));
    } finally { if (mounted) setState(() => _completing = false); }
  }
}
```

- [ ] **Step 6: Commit**

```bash
git add . && git commit -m "feat(active-order): navigation to client, evidence upload, complete wash"
```

---

## Task 8: Chat, Earnings & Rate Client

**Files:**
- Create: `lib/features/chat/presentation/screens/chat_screen.dart`
- Create: `lib/features/earnings/presentation/screens/earnings_screen.dart`
- Create: `lib/features/reviews/presentation/screens/rate_client_screen.dart`

- [ ] **Step 1: Write earnings_screen.dart**

```dart
import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import '../../../../core/theme/app_theme.dart';

// Sample data — replace with API call
final _sampleJobs = [
  {'date': '28 May', 'client': 'Ani P.', 'service': 'Standard + Interior',
   'total': 7000.0, 'payout': 5600.0},
  {'date': '28 May', 'client': 'Karen G.', 'service': 'Quick Wash',
   'total': 3500.0, 'payout': 2800.0},
  {'date': '27 May', 'client': 'Aram S.', 'service': 'Quick Wash',
   'total': 3500.0, 'payout': 2800.0},
];

class EarningsScreen extends StatefulWidget {
  const EarningsScreen({super.key});
  @override
  State<EarningsScreen> createState() => _EarningsScreenState();
}

class _EarningsScreenState extends State<EarningsScreen> {
  int _periodIndex = 0;
  final _periods = ['Today', 'This Week', 'This Month'];

  @override
  Widget build(BuildContext context) {
    final fmt = NumberFormat('#,##0', 'en_US');
    final total = _sampleJobs.fold<double>(0, (s, j) => s + (j['payout'] as double));

    return Scaffold(
      appBar: AppBar(title: const Text('Earnings')),
      body: Column(
        children: [
          // Period toggle
          Padding(
            padding: const EdgeInsets.all(16),
            child: Row(
              children: _periods.asMap().entries.map((e) => Expanded(
                child: GestureDetector(
                  onTap: () => setState(() => _periodIndex = e.key),
                  child: Container(
                    padding: const EdgeInsets.symmetric(vertical: 10),
                    margin: const EdgeInsets.symmetric(horizontal: 4),
                    decoration: BoxDecoration(
                      color: _periodIndex == e.key
                          ? AppTheme.primary : Colors.grey.shade100,
                      borderRadius: BorderRadius.circular(8),
                    ),
                    child: Text(e.value,
                        textAlign: TextAlign.center,
                        style: TextStyle(
                          fontWeight: FontWeight.w600,
                          color: _periodIndex == e.key ? Colors.white : AppTheme.textSecondary,
                          fontSize: 13,
                        )),
                  ),
                ),
              )).toList(),
            ),
          ),
          // Summary card
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 16),
            child: Container(
              padding: const EdgeInsets.all(20),
              decoration: BoxDecoration(
                gradient: const LinearGradient(
                  colors: [AppTheme.primary, AppTheme.accent],
                  begin: Alignment.topLeft, end: Alignment.bottomRight,
                ),
                borderRadius: BorderRadius.circular(16),
              ),
              child: Row(
                children: [
                  Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text('${fmt.format(total)} AMD',
                          style: const TextStyle(color: Colors.white,
                              fontWeight: FontWeight.bold, fontSize: 24)),
                      const Text('Total Payout', style: TextStyle(color: Colors.white70)),
                    ],
                  ),
                  const Spacer(),
                  Column(
                    crossAxisAlignment: CrossAxisAlignment.end,
                    children: [
                      Text('${_sampleJobs.length} jobs',
                          style: const TextStyle(color: Colors.white,
                              fontWeight: FontWeight.bold, fontSize: 18)),
                      Container(
                        padding: const EdgeInsets.symmetric(horizontal: 8, vertical: 4),
                        decoration: BoxDecoration(
                          color: Colors.white.withOpacity(0.2),
                          borderRadius: BorderRadius.circular(8),
                        ),
                        child: const Text('PENDING', style: TextStyle(color: Colors.white, fontSize: 11)),
                      ),
                    ],
                  ),
                ],
              ),
            ),
          ),
          const SizedBox(height: 16),
          const Padding(
            padding: EdgeInsets.symmetric(horizontal: 16),
            child: Align(
              alignment: Alignment.centerLeft,
              child: Text('Per Job Breakdown',
                  style: TextStyle(fontWeight: FontWeight.bold, fontSize: 15)),
            ),
          ),
          Expanded(
            child: ListView.separated(
              padding: const EdgeInsets.all(16),
              itemCount: _sampleJobs.length,
              separatorBuilder: (_, __) => const Divider(height: 1),
              itemBuilder: (_, i) {
                final j = _sampleJobs[i];
                return ListTile(
                  title: Text(j['service'] as String,
                      style: const TextStyle(fontWeight: FontWeight.w600)),
                  subtitle: Text('${j['client']} • ${j['date']}'),
                  trailing: Column(
                    mainAxisAlignment: MainAxisAlignment.center,
                    crossAxisAlignment: CrossAxisAlignment.end,
                    children: [
                      Text('${fmt.format(j['payout'])} AMD',
                          style: const TextStyle(fontWeight: FontWeight.bold,
                              color: AppTheme.success)),
                      Text('of ${fmt.format(j['total'])} AMD',
                          style: const TextStyle(color: Colors.grey, fontSize: 11)),
                    ],
                  ),
                );
              },
            ),
          ),
        ],
      ),
    );
  }
}
```

- [ ] **Step 2: Write rate_client_screen.dart**

```dart
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import '../../../../core/theme/app_theme.dart';

class StarRatingWidget extends StatefulWidget {
  final int initial;
  final ValueChanged<int> onChanged;
  const StarRatingWidget({super.key, this.initial = 0, required this.onChanged});
  @override
  State<StarRatingWidget> createState() => _StarState();
}

class _StarState extends State<StarRatingWidget> {
  late int _r;
  @override
  void initState() { super.initState(); _r = widget.initial; }

  @override
  Widget build(BuildContext context) => Row(
    mainAxisAlignment: MainAxisAlignment.center,
    children: List.generate(5, (i) => GestureDetector(
      onTap: () { setState(() => _r = i + 1); widget.onChanged(i + 1); },
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 4),
        child: Icon(i < _r ? Icons.star : Icons.star_border,
            color: Colors.amber, size: 40),
      ),
    )),
  );
}

class RateClientScreen extends ConsumerStatefulWidget {
  final String orderId;
  const RateClientScreen({super.key, required this.orderId});
  @override
  ConsumerState<RateClientScreen> createState() => _State();
}

class _State extends ConsumerState<RateClientScreen> {
  int _rating = 0;
  final _comment = TextEditingController();
  bool _loading = false;

  @override
  Widget build(BuildContext context) => Scaffold(
    appBar: AppBar(title: const Text('Rate the Client')),
    body: Padding(
      padding: const EdgeInsets.all(24),
      child: Column(
        children: [
          const SizedBox(height: 16),
          const CircleAvatar(radius: 36, backgroundColor: AppTheme.primary,
              child: Text('A', style: TextStyle(color: Colors.white, fontSize: 24))),
          const SizedBox(height: 12),
          const Text('Ani P.', style: TextStyle(fontWeight: FontWeight.bold, fontSize: 18)),
          const SizedBox(height: 24),
          StarRatingWidget(onChanged: (r) => setState(() => _rating = r)),
          const SizedBox(height: 24),
          TextField(controller: _comment, maxLines: 3,
              decoration: const InputDecoration(hintText: 'Optional comment...')),
          const Spacer(),
          ElevatedButton(
            onPressed: _rating == 0 || _loading ? null : _submit,
            child: _loading ? const CircularProgressIndicator(color: Colors.white)
                : const Text('Submit & Finish'),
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
    // POST /api/reviews with orderId, rating, comment
    await Future.delayed(const Duration(milliseconds: 500)); // stub
    if (mounted) context.go('/home');
  }
}
```

- [ ] **Step 3: Commit**

```bash
git add . && git commit -m "feat(chat,earnings,reviews): chat screen, earnings dashboard, rate client"
```

---

## Task 9: Profile, Order History & Polish

**Files:**
- Create: `lib/features/profile/presentation/screens/profile_screen.dart`
- Create: `lib/features/orders/presentation/screens/order_history_screen.dart`

- [ ] **Step 1: Write profile_screen.dart**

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
          child: Column(
            children: [
              CircleAvatar(
                radius: 40,
                backgroundColor: AppTheme.primary,
                child: const Text('AK',
                    style: TextStyle(fontSize: 24, color: Colors.white, fontWeight: FontWeight.bold)),
              ),
              const SizedBox(height: 12),
              const Text('Armen Khachatryan',
                  style: TextStyle(fontWeight: FontWeight.bold, fontSize: 18)),
              const Text('+374 91 234 567', style: TextStyle(color: Colors.grey)),
            ],
          ),
        ),
        const SizedBox(height: 16),
        // Stats row
        Padding(
          padding: const EdgeInsets.symmetric(horizontal: 24),
          child: Row(
            children: [
              _StatChip(label: '127', sub: 'jobs'),
              _StatChip(label: '4.7★', sub: 'rating'),
              _StatChip(label: '0', sub: 'strikes'),
            ],
          ),
        ),
        const Divider(height: 32),
        ListTile(
          leading: const Icon(Icons.support_agent_outlined),
          title: const Text('Contact Admin'),
          trailing: const Icon(Icons.chevron_right),
          onTap: () => context.push('/chat/admin'),
        ),
        const Divider(height: 1),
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

class _StatChip extends StatelessWidget {
  final String label;
  final String sub;
  const _StatChip({required this.label, required this.sub});

  @override
  Widget build(BuildContext context) => Expanded(
    child: Container(
      margin: const EdgeInsets.symmetric(horizontal: 4),
      padding: const EdgeInsets.symmetric(vertical: 12),
      decoration: BoxDecoration(
        color: AppTheme.primary.withOpacity(0.08),
        borderRadius: BorderRadius.circular(10),
      ),
      child: Column(
        children: [
          Text(label, style: const TextStyle(fontWeight: FontWeight.bold,
              fontSize: 16, color: AppTheme.primary)),
          Text(sub, style: const TextStyle(color: Colors.grey, fontSize: 12)),
        ],
      ),
    ),
  );
}
```

- [ ] **Step 2: Write order_history_screen.dart**

```dart
import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import '../../../../core/theme/app_theme.dart';

final _sampleHistory = [
  {'date': '28 May 2026', 'client': 'Ani P.', 'service': 'Standard Wash',
   'payout': 4400.0, 'status': 'COMPLETED'},
  {'date': '27 May 2026', 'client': 'Karen G.', 'service': 'Quick Wash',
   'payout': 2800.0, 'status': 'COMPLETED'},
];

class OrderHistoryScreen extends StatelessWidget {
  const OrderHistoryScreen({super.key});

  @override
  Widget build(BuildContext context) {
    final fmt = NumberFormat('#,##0', 'en_US');
    return Scaffold(
      appBar: AppBar(title: const Text('Order History')),
      body: _sampleHistory.isEmpty
          ? const Center(child: Text('No completed orders yet'))
          : ListView.separated(
              itemCount: _sampleHistory.length,
              separatorBuilder: (_, __) => const Divider(height: 1),
              itemBuilder: (_, i) {
                final o = _sampleHistory[i];
                return ListTile(
                  title: Text(o['service'] as String,
                      style: const TextStyle(fontWeight: FontWeight.bold)),
                  subtitle: Text('${o['client']} • ${o['date']}'),
                  trailing: Column(
                    mainAxisAlignment: MainAxisAlignment.center,
                    crossAxisAlignment: CrossAxisAlignment.end,
                    children: [
                      Text('${fmt.format(o['payout'])} AMD',
                          style: const TextStyle(fontWeight: FontWeight.bold,
                              color: AppTheme.success)),
                      Container(
                        padding: const EdgeInsets.symmetric(horizontal: 6, vertical: 2),
                        decoration: BoxDecoration(
                          color: Colors.green.shade100,
                          borderRadius: BorderRadius.circular(6),
                        ),
                        child: Text('COMPLETED',
                            style: TextStyle(color: Colors.green.shade800,
                                fontSize: 10, fontWeight: FontWeight.bold)),
                      ),
                    ],
                  ),
                );
              },
            ),
    );
  }
}
```

- [ ] **Step 3: Write WorkerScaffold (bottom nav)**

```dart
// lib/app.dart
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:go_router/go_router.dart';
import 'core/router/app_router.dart';
import 'core/theme/app_theme.dart';

class CarBroWorkerApp extends ConsumerWidget {
  const CarBroWorkerApp({super.key});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    return MaterialApp.router(
      title: 'Car-bro Worker',
      theme: AppTheme.light,
      routerConfig: ref.watch(routerProvider),
    );
  }
}

class WorkerScaffold extends ConsumerWidget {
  final Widget child;
  const WorkerScaffold({super.key, required this.child});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final location = GoRouterState.of(context).matchedLocation;
    return Scaffold(
      body: child,
      bottomNavigationBar: NavigationBar(
        selectedIndex: _index(location),
        onDestinationSelected: (i) {
          switch (i) {
            case 0: context.go('/home');
            case 1: context.go('/order-history');
            case 2: context.go('/earnings');
            case 3: context.go('/profile');
          }
        },
        destinations: const [
          NavigationDestination(icon: Icon(Icons.home_outlined), label: 'Home'),
          NavigationDestination(icon: Icon(Icons.receipt_outlined), label: 'Orders'),
          NavigationDestination(icon: Icon(Icons.account_balance_wallet_outlined), label: 'Earnings'),
          NavigationDestination(icon: Icon(Icons.person_outline), label: 'Profile'),
        ],
      ),
    );
  }

  int _index(String loc) {
    if (loc.startsWith('/home')) return 0;
    if (loc.startsWith('/order-history')) return 1;
    if (loc.startsWith('/earnings')) return 2;
    if (loc.startsWith('/profile')) return 3;
    return 0;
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
git add . && git commit -m "feat(profile,history,polish): profile screen, order history, bottom nav complete"
```
