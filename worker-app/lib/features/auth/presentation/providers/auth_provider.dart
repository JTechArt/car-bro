import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../data/auth_remote_data_source.dart';
import '../../data/auth_repository.dart';
import '../../../../core/storage/secure_storage.dart';
import '../../../../core/network/dio_client.dart';

enum WorkerAuthStatus { unauthenticated, loading, pendingApproval, active, suspended }

final workerAuthStatusProvider = StateProvider<WorkerAuthStatus>(
    (_) => WorkerAuthStatus.unauthenticated);

final authRepositoryProvider = Provider((ref) => AuthRepository(
  ref.watch(authRemoteDataSourceProvider),
  SecureStorage(),
));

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
    final result = await AsyncValue.guard(() => _repository.verifyOtp(phone, code, role));
    state = result;
    if (result is AsyncData) {
      _ref.read(workerAuthStatusProvider.notifier).state = WorkerAuthStatus.active;
    }
  }

  Future<void> signOut() async {
    await _repository.signOut();
    _ref.read(workerAuthStatusProvider.notifier).state = WorkerAuthStatus.unauthenticated;
  }
}

final authNotifierProvider = StateNotifierProvider<AuthNotifier, AsyncValue<void>>(
    (ref) => AuthNotifier(ref.watch(authRepositoryProvider), ref));
