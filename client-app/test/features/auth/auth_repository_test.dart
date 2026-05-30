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
    when(mockDataSource.verifyOtp(any, any, any)).thenAnswer((_) async =>
        const TokenPairModel(accessToken: 'access123', refreshToken: 'refresh456'));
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
