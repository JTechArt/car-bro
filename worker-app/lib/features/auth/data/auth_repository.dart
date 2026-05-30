import 'auth_remote_data_source.dart';
import 'models/token_pair_model.dart';
import '../../../core/storage/secure_storage.dart';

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
