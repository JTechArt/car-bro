import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../data/auth_remote_data_source.dart';
import '../../data/auth_repository.dart';
import '../../../../core/storage/secure_storage.dart';

final authRepositoryProvider = Provider((ref) => AuthRepository(
  ref.watch(authRemoteDataSourceProvider),
  SecureStorage(),
));

enum AuthStatus { unknown, unauthenticated, authenticated }

final authStatusProvider = FutureProvider<AuthStatus>((ref) async {
  final token = await SecureStorage().readAccessToken();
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

  Future<void> signOut() async => _repository.signOut();
}

final authNotifierProvider = StateNotifierProvider<AuthNotifier, AsyncValue<void>>(
    (ref) => AuthNotifier(ref.watch(authRepositoryProvider)));
