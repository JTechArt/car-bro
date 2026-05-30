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
