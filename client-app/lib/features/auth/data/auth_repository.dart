import 'auth_remote_data_source.dart';
import '../../../core/storage/secure_storage.dart';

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
