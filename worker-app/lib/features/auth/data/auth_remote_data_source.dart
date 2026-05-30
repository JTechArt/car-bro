import 'package:flutter_riverpod/flutter_riverpod.dart';
import '../../../core/network/dio_client.dart';
import '../../../core/network/api_endpoints.dart';
import 'models/token_pair_model.dart';

final authRemoteDataSourceProvider =
    Provider((ref) => AuthRemoteDataSource(ref.watch(dioClientProvider)));

class AuthRemoteDataSource {
  final DioClient _client;
  AuthRemoteDataSource(this._client);

  Future<void> sendOtp(String phone) =>
      _client.post(ApiEndpoints.sendOtp, data: {'phone': phone, 'role': 'WORKER'});

  Future<TokenPairModel> verifyOtp(String phone, String code, String role) async {
    final data = await _client.post<Map<String, dynamic>>(
      ApiEndpoints.verifyOtp,
      data: {'phone': phone, 'code': code, 'role': role},
    );
    return TokenPairModel.fromJson(data);
  }

  Future<void> submitRegistration(String phone, String idPhotoUrl) =>
      _client.post(ApiEndpoints.workerRegister, data: {
        'phone': phone,
        'idPhotoUrl': idPhotoUrl,
      });
}
